# 6장 영속성 어댑터 구현하기: 창고 간 재고 이동

『만들면서 배우는 클린 아키텍처』(1판) 6장의 개념을 송금이 아닌 재고 이동으로 새로 작성한 예제다.
4장이 정한 아웃고잉 포트를 JPA와 MySQL로 구현한다.

## 실행

Java 21과 Docker가 필요하다. 저장소 루트에서 실행한다. 테스트는 MySQL 8.4 컨테이너를 직접 띄운다.

```bash
./gradlew test --tests '*chapter06*'
```

애플리케이션을 띄우려면 MySQL을 먼저 준비한다. 웹 어댑터가 없으므로 스키마 생성과 빈 연결까지만 확인할 수 있다.

```bash
docker run -d --name inventory-mysql -p 3306:3306 \
  -e MYSQL_DATABASE=inventory -e MYSQL_USER=inventory -e MYSQL_PASSWORD=local -e MYSQL_ROOT_PASSWORD=local mysql:8.4
DB_PASSWORD=local ./gradlew bootRun -Pchapter=06
```

## 구조

```
com.example.inventory
├── chapter04                        도메인, 유스케이스, 아웃고잉 포트. 그대로 가져다 쓴다
└── chapter06
    ├── Chapter06Application         4장과 6장 패키지만 스캔한다
    ├── application/port/out         목록 조회용 포트 하나
    └── adapter/out/persistence      포트 구현체. 모두 package-private
```

설정은 `src/main/resources/application-chapter06.yml`에, 스키마는 `src/main/resources/chapter06/migration`에 있다.
실행 클래스와 테스트가 `chapter06` 프로파일을 켜서 이 설정을 읽는다.

| 책의 개념 | 이 예제 |
| --- | --- |
| 코어가 정한 포트를 구현하는 플러그인 | `StockPersistenceAdapter`, `StockTransferPersistenceAdapter` |
| 도메인과 다른 영속성 모델 | `StockJpaEntity`, `StockTransferJpaEntity` |
| 두 모델 사이의 변환 | `StockPersistenceMapper` |
| 좁은 포트 | 읽기와 쓰기, 재고와 이동 기록을 나눈 포트 5개 |
| 트랜잭션 경계 | 4장의 `TransferStockService.transfer` |

도메인의 식별자는 (창고, SKU)이고 테이블의 기본 키는 숫자 대리 키다. 이 차이를 어댑터 안에 가둔다.

## 동시성을 지키는 네 가지

아래 코드를 하나씩 망가뜨리면 해당 테스트가 실패하는 것을 확인했다.

| 지키는 것 | 코드 | 없으면 |
| --- | --- | --- |
| 가진 수량만큼만 이동 | `findForUpdate`의 비관적 쓰기 잠금 | 동시 이동 테스트가 실패한다 |
| 반대 방향 이동의 교착 방지 | 서비스가 `StockId` 순서로 잠금 | MySQL이 교착을 감지해 이동이 실패한다 |
| 같은 요청은 한 번만 처리 | 잠근 다음에 멱등키 조회 | 스냅샷이 먼저 만들어져 앞 요청의 기록이 보이지 않는다 |
| 전부 저장 또는 전부 취소 | 서비스의 `@Transactional` | 출고만 저장된다 |

세 번째는 MySQL의 기본 격리 수준인 REPEATABLE READ 때문이다. 트랜잭션의 첫 일반 조회가 스냅샷을 만들고, 이후의 일반 조회는 그 시점만 본다.
잠금 조회는 스냅샷이 아니라 최신 행을 읽는다.

같은 멱등키로 서로 다른 재고를 옮기는 요청은 잠그는 행이 달라 기다리지 않는다. 이 경우는 유일 제약이 막고, 어댑터가 위반을 `IdempotencyKeyConflictException`으로 바꾼다.

## 만들면서 드러난 함정

- **잠금 조회가 옛 값을 돌려준다.** 같은 트랜잭션에서 엔티티를 먼저 읽었다면, Hibernate는 잠금 조회로 최신 행을 읽고도 이미 관리 중인 엔티티를 돌려준다. 그래서 `findById`는 엔티티 대신 수량만 읽는다.
- **재시도 응답의 시각이 달라진다.** 자바의 시각은 나노초까지, `DATETIME(6)`은 마이크로초까지다. `Clock` 빈이 마이크로초 단위로 세게 했다.
- **`save`가 SELECT를 먼저 보낸다.** ID를 애플리케이션이 만들면 Spring Data가 새 엔티티인지 알 수 없다. `StockTransferJpaEntity`는 `Persistable`로 새 엔티티임을 알린다.
- **제약 위반이 커밋할 때 드러난다.** 이동 기록은 `saveAndFlush`로 바로 INSERT해야 어댑터 안에서 예외를 바꿀 수 있다.

## 조회 전용 경로

재고 목록은 업무 규칙이 필요 없으므로 엔티티와 도메인 모델을 거치지 않고 `StockSummary`로 바로 읽는다.
페이지는 `OFFSET` 대신 마지막 SKU 다음부터 읽는 방식으로 나눈다.

## 책과 다른 점

책은 계좌의 활동 목록을 저장하고 잔액을 계산한다. 여기서는 현재 수량을 `stock`에 두고, 이동 기록은 `stock_transfer`에 추가만 한다.
현재 수량이 한 행에 있어야 그 행을 잠가 동시 이동을 줄 세울 수 있다.

## 가정

확인받지 않고 정한 것이다. 실제 도메인에 적용할 때 먼저 확인한다.

- 한 재고에 이동이 몰리면 잠금 대기가 길어진다. 재고 하나당 처리량이 중요하면 다른 방식이 필요하다.
- 잠금 대기 시간은 MySQL 기본값(50초)을 그대로 쓴다. 운영에서는 줄이는 편이 낫다.
- 입고 창고에도 재고 행이 미리 있어야 한다. 4장의 가정을 따른다.
- 이동 기록은 지우지 않는다. 멱등키의 보관 기간도 정하지 않았다.

## 다루지 않은 것

- 단순한 모델에 `@Entity`를 겸용하는 방식과의 비교
- DB 저장과 메시지 발행을 함께 보장하는 아웃박스
