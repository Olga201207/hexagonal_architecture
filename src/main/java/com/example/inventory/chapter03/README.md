# 3장 코드 구성하기: 창고 간 재고 이동

패키지만 보고도 기능과 아키텍처를 알 수 있게 코드를 배치한 예제다.
한 창고의 재고를 다른 창고로 옮기는 유스케이스 하나를 웹 요청부터 DB까지 구현했다.

## 실행

저장소 루트에서 실행한다. JDK 21이 필요하다. DB는 메모리 H2를 쓰므로 따로 설치하지 않는다.

```bash
./gradlew test --tests '*chapter03*'                           # 3장 테스트
./gradlew test --tests '*chapter03*HexagonalArchitectureTest'  # 3장 구조 검사만
./gradlew bootRun -Pchapter=03                                 # 3장 애플리케이션 실행
```

## 패키지 구조

```
com.example.inventory.chapter03       재고 기능의 3장 버전
├── domain                            Stock, Quantity, Sku, WarehouseId
├── application
│   ├── port/in                       TransferStockUseCase, TransferStockCommand
│   ├── port/out                      LoadStockPort, SaveStockPort
│   └── service                       TransferStockService        (package-private)
└── adapter
    ├── in/web                        TransferStockController 등  (package-private)
    └── out/persistence               StockPersistenceAdapter 등  (package-private)
```

의존성은 `adapter` → `application` → `domain` 방향으로만 향한다.
서비스와 어댑터는 `public`이 아니므로 다른 패키지에서 직접 쓸 수 없고, 스프링이 공개된 포트에 연결한다.

## 규칙을 강제하는 방법

| 규칙 | 막는 수단 |
| --- | --- |
| 다른 패키지에서 서비스와 어댑터를 직접 참조하지 않는다 | 컴파일러 (package-private) |
| 서비스와 어댑터를 `public`으로 열지 않는다 | ArchUnit |
| `domain`은 자바 외의 것에 의존하지 않는다 | ArchUnit |
| `application`은 `adapter`에 의존하지 않는다 | ArchUnit |
| `application`은 스프링에서 `stereotype`과 `transaction.annotation`만 쓴다 | ArchUnit |
| 포트는 서비스에 의존하지 않는다 | ArchUnit |
| 인커밍 어댑터는 아웃고잉 포트, 서비스, 아웃고잉 어댑터를 쓰지 않는다 | ArchUnit |
| 아웃고잉 어댑터는 인커밍 포트, 서비스, 인커밍 어댑터를 쓰지 않는다 | ArchUnit |

- `HexagonalRules`: 규칙의 정의
- `HexagonalArchitectureTest`: 실제 코드가 규칙을 지키는지 검사
- `HexagonalRulesDetectViolationTest`: `com.example.violation.chapter03`의 잘못된 코드를 각 규칙이 잡아내는지 검사

직접 확인하려면 `Stock`에 `org.springframework.stereotype.Component`를 붙이고 구조 검사를 실행한다.

## 책에서 정하지 않아 직접 고른 것

- **도메인**: 책의 송금 대신 창고 간 재고 이동을 썼다.
- **서비스의 스프링 애너테이션**: `@Service`와 `@Transactional`은 허용했다. 완전히 막으려면 빈 등록과 트랜잭션을 바깥에서 설정해야 한다.
- **도착 창고에 재고 행이 없을 때**: 오류로 보지 않고 수량 0에서 새로 만든다.
- **즉시 이동**: 요청하면 두 창고의 수량이 한 트랜잭션에서 바뀐다. 실제 물류의 출고, 운송, 입고 단계는 없다.

## 그대로 운영에 쓰면 안 되는 부분

- 같은 재고를 동시에 바꾸면 `@Version`이 나중 요청을 실패시키지만, 재시도나 409 변환이 없어 500이 나간다. 동시 요청 테스트도 없다.
- 창고나 상품이 실제로 존재하는지 확인하지 않는다.
- H2에 테이블을 자동 생성한다. 운영에는 실제 DB와 마이그레이션 도구가 필요하다.
