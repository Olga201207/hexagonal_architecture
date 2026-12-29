# 4장 유스케이스 구현하기: 창고 간 재고 이동

『만들면서 배우는 클린 아키텍처』(1판) 4장의 개념을 송금이 아닌 재고 이동으로 새로 작성한 예제다.
한 창고의 SKU 재고를 다른 창고로 옮긴다.

## 실행

Java 21이 필요하다. 저장소 루트에서 실행한다.

```bash
./gradlew test --tests 'com.example.inventory.chapter04.*'
```

스프링 컨텍스트와 DB 없이 도는 단위 테스트다. 웹과 영속성 어댑터가 없으므로 이 장에는 실행할 애플리케이션이 없다.
어댑터를 만드는 장이 `com.example.inventory.chapter04`를 함께 스캔해 이 장의 서비스를 가져다 쓴다.

## 구조

```
com.example.inventory.chapter04
├── domain                 규칙과 값 객체. 스프링을 모른다
└── application
    ├── port/in            TransferStockUseCase, GetStockLevelQuery와 입출력 모델
    ├── port/out           재고와 이동 기록을 읽고 저장하는 포트
    └── service            포트 구현체. package-private
```

| 책의 개념 | 이 예제 |
| --- | --- |
| 도메인 엔티티가 지키는 규칙 | `Stock.ship` |
| 입력 모델 | `TransferStockCommand` |
| 유스케이스와 구현체 | `TransferStockUseCase`, `TransferStockService` |
| 유스케이스별 출력 모델 | `TransferStockResult` |
| 읽기 전용 쿼리 | `GetStockLevelQuery` |

## 검증을 어디에 두는가

기준은 "현재 상태를 봐야 판단할 수 있는가"이다.

| 검증 | 상태가 필요한가 | 위치 | 예외 |
| --- | --- | --- | --- |
| 창고 코드, SKU, 멱등키의 형식, 음수 수량 | 아니요 | 값 객체 | `IllegalArgumentException` |
| 누락된 값, 수량 0, 같은 창고 | 아니요 | `TransferStockCommand` | `InvalidCommandException` |
| 보유 수량 부족 | 예 | `Stock` | `InsufficientStockException` |
| 취급하지 않는 SKU | 예 | 서비스의 조회 | `StockNotFoundException` |
| 다른 내용에 재사용한 멱등키 | 예 | `StockTransfer` | `IdempotencyKeyConflictException` |

아래 세 예외는 `InventoryException`의 하위 타입이다. 웹 어댑터는 이 타입으로 입력 오류와 업무 규칙 위반을 구분할 수 있다.

## 멱등키

- 같은 키, 같은 내용: 재고를 다시 옮기지 않고 처음 결과를 반환한다.
- 같은 키, 다른 내용: 거절한다.
- 실패한 요청은 기록하지 않는다. 재고가 채워지면 같은 키로 다시 시도할 수 있다.

서비스는 두 재고를 잠근 다음에 키를 조회한다. 먼저 조회하면 동시에 들어온 같은 요청 둘이 모두 "처음"으로 판단할 수 있다.
같은 키로 서로 다른 재고를 옮기는 동시 요청은 잠금으로 막히지 않으므로, 저장소의 유일 제약이 마지막으로 막아야 한다.

## 어댑터가 지켜야 할 것

- `findByIdForUpdate`는 트랜잭션이 끝날 때까지 행을 잠근다. 서비스는 이동 방향과 무관하게 `StockId` 순서로 잠가 교착을 피한다.
- 이동 기록의 멱등키에 대소문자를 구분하는 유일 제약을 두고, 위반을 `IdempotencyKeyConflictException`으로 바꾼다.
- 서비스가 `Clock`을 주입받으므로, 조립할 때 `Clock` 빈을 등록한다.

## 이 테스트가 확인하지 않는 것

메모리 페이크는 락, 롤백, 유일 제약의 동시성을 흉내 내지 않는다. 다음은 실제 DB를 쓰는 영속성 장에서 확인해야 한다.

- 동시에 이동해도 재고가 맞는지
- 같은 멱등키가 동시에 들어와도 한 번만 처리되는지
- 저장 도중 실패하면 전부 롤백되는지 (`@Transactional`은 스프링 없이 동작하지 않는다)

## 가정

업무 규칙을 확인받지 않고 정한 것이다. 실제 도메인에 적용할 때 먼저 확인한다.

- 이동은 즉시 끝난다. 실제 물류처럼 출고와 입고 사이에 "운송 중" 상태가 있다면 이동을 상태가 있는 애그리거트로 바꾸고, 출고와 입고를 별도 트랜잭션으로 나눠야 한다.
- 한 트랜잭션에서 두 `Stock`을 함께 바꾼다. 애그리거트 하나만 바꾸라는 DDD의 일반 원칙보다 즉시 일관성을 택한 것이다.
- 입고 창고에도 그 SKU의 재고 행이 미리 있어야 한다. 수량은 0이어도 된다.
- 주문에 할당된 예약 재고는 구분하지 않는다.
- 코드 형식(`[A-Z0-9-]`, 최대 32자)과 멱등키 길이(최대 64자)는 임의로 정했다.
