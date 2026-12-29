# 9장 애플리케이션 조립하기: 재고 이동 앱

4장의 유스케이스, 5장의 API, 6장의 DB 코드를 이어 실제로 실행되는 앱으로 만든다. 앞 장의 코드는 고치지 않았다.
조립은 구현 클래스를 고르고 연결하는 일이다. 이 일을 한곳에 모아야 유스케이스가 웹과 DB를 모르는 채로 남는다.

## 실행

Java 21과 Docker가 필요하다. 저장소 루트에서 실행한다.

```bash
docker run -d --name inventory-chapter09-mysql -p 3306:3306 \
  -e MYSQL_DATABASE=inventory_chapter09 -e MYSQL_USER=inventory -e MYSQL_PASSWORD=local -e MYSQL_ROOT_PASSWORD=local mysql:8.4
SPRING_PROFILES_ACTIVE=local DB_PASSWORD=local ./gradlew bootRun -Pchapter=09
```

`local`을 켜면 연습용 재고(서울 100개, 부산 0개)가 들어간다. 다른 터미널에서 요청을 보낸다.

```bash
# 서울에서 부산으로 30개 이동. 두 번 보내도 한 번만 움직인다.
curl -i localhost:8080/stock-transfers -H 'Content-Type: application/json' -H 'Idempotency-Key: move-1' \
  -d '{"fromWarehouseId": "SEOUL-1", "toWarehouseId": "BUSAN-1", "sku": "KB-87", "quantity": 30}'

curl -i localhost:8080/warehouses/BUSAN-1/stocks/KB-87

curl -i localhost:8080/freight-quotes -H 'Content-Type: application/json' \
  -d '{"fromWarehouseId": "SEOUL-1", "toWarehouseId": "BUSAN-1", "quantity": 10}'
```

테스트는 MySQL 컨테이너를 직접 띄운다.

```bash
./gradlew test --tests '*chapter09*'
```

## 구조

```
com.example.inventory.chapter09
├── Chapter09Application     9장 패키지만 스캔한다
├── configuration            앞 장의 코드를 모듈 단위로 골라 온다
│   ├── UseCaseModuleConfiguration       4장의 서비스, Clock
│   ├── WebModuleConfiguration           5장의 컨트롤러와 예외 변환
│   └── PersistenceModuleConfiguration   6장과 9장의 DB 어댑터
├── common                   @UseCase, @WebAdapter, @PersistenceAdapter
├── freight                  이 장에서 더한 운임 견적 기능
└── plain                    스프링 없이 new로 조립한 예
```

운임 견적은 재고를 옮기기 전에 운송비를 계산해 저장하는 기능이다. 환경마다 다른 구현을 끼우는 예가 필요해서 더했다.

## 세 가지 조립 방법

| 방법 | 이 예제 | 고르는 기준 |
| --- | --- | --- |
| 평범한 코드 | `PlainJavaFreightQuote` | 스프링이 없는 도구나 단위 테스트. 조립할 클래스가 모두 `public`이어야 한다 |
| 클래스패스 스캐닝 | 4, 5, 6장의 클래스와 `@UseCase` 등을 붙인 클래스 | 직접 작성한 클래스의 기본값. package-private을 유지할 수 있다 |
| 자바 컨피그 | `FreightRateConfiguration`, `Clock` 빈 | 라이브러리 객체, 또는 조건에 따라 구현을 고를 때 |

`QuoteFreightService`와 `FixedFreightRateAdapter`는 `plain` 패키지가 `new`로 부르기 때문에 `public`이다. 첫 번째 방법의 단점이 그대로 드러난 것이다.
4장의 `TransferStockService`는 package-private이라 9장에서 `new`로 만들 수 없고, 그래서 평범한 코드의 예는 운임 견적으로 만들었다.

## 환경마다 다른 구현

| 프로파일 | 요율 | 연습용 재고 |
| --- | --- | --- |
| `local` | `FixedFreightRateAdapter`: 항상 개당 150원 | 넣는다 |
| `local`이 없음 | `CarrierApiFreightRateAdapter`: 운송사 API 호출 | 넣지 않는다 |

실제 구현의 조건은 `prod`가 아니라 `!local`이다. 서버에서 프로파일을 빠뜨렸을 때 가짜 요율로 견적을 내지 않게 하기 위해서다.
이때 API 주소까지 없으면 앱이 뜨지 않는다. 주소는 환경 변수로 넣는다.

```bash
INVENTORY_FREIGHT_CARRIERAPI_BASEURL=https://carrier.example.com
```

`local`로 띄웠던 DB를 `local` 없이 다시 쓰면 Flyway(DB 변경 이력을 관리하는 도구)가 연습용 데이터의 이력을 보고 실행을 거부한다. 새 DB를 쓰면 된다.

## 조립할 때 걸리는 함정

- **스캔 범위가 넓으면 필요 없는 것까지 들어온다.** `com.example.inventory` 전체를 스캔하면 다른 장의 같은 이름 클래스가 충돌한다. 어댑터와 서비스 패키지만 지정했다.
- **실행 클래스 밖의 엔티티와 리포지토리는 저절로 찾지 못한다.** 그래서 `@EntityScan`과 `@EnableJpaRepositories`를 썼다. 모든 코드가 실행 클래스 아래에 있는 보통의 앱에는 필요 없다.
- **앞 장의 설정 파일은 따라오지 않는다.** 5장의 `accept-float-as-int: false`를 다시 적지 않으면 수량 1.5가 1로 들어온다.
- **공통 예외 핸들러가 새 예외를 500으로 바꾼다.** 5장의 핸들러는 모르는 예외를 모두 500으로 응답한다. 요율 조회 실패는 컨트롤러 안의 핸들러가 먼저 받아 503으로 응답한다.
- **같은 클래스 안에서 부른 `@Transactional`은 동작하지 않는다.** `SelfInvocationTest`가 문제와 두 가지 해결 방법(다른 빈으로 나누기, `TransactionTemplate`)을 보여 준다.
- **외부 API 호출을 트랜잭션으로 감싸지 않는다.** 응답을 기다리는 동안 DB 커넥션을 붙잡기 때문에 `QuoteFreightService`에는 `@Transactional`이 없다.

## 테스트

| 테스트 | 띄우는 범위 |
| --- | --- |
| `Chapter09ApplicationTest` | 앱 전체와 MySQL. 실제 HTTP 요청이 DB에 반영되는지 확인한다 |
| `PersistenceModuleConfigurationTest` | 영속성 모듈과 MySQL만 |
| `QuoteFreightControllerTest` | 웹만 |
| `FreightRateConfigurationTest` | 요율 설정만. 환경마다 어떤 구현이 등록되는지 확인한다 |
| 나머지 | 앱을 띄우지 않는다 |

## 책에 있는 것과 더한 것

| 내용 | 출처 |
| --- | --- |
| 세 가지 조립 방법, 역할을 드러내는 어노테이션, 모듈별 설정 클래스 | 책 9장 |
| 내부 호출 확인, 환경별 구현 | 정리 노트의 예제 목록 |
| 앞 장을 이은 실행 앱, 설정 누락 시 실행 중단, 외부 API의 시간 제한 | 현업에서 쓰기 좋게 더함 |

## 추측해서 정한 것

확인받지 않고 정한 것이다. 실제 도메인에 적용할 때 먼저 확인한다.

- 운임은 `개당 요율 × 수량`이다. 무게, 부피, 최소 운임은 고려하지 않는다.
- 운송사 API의 모양(`GET /rates?from=&to=` → `{"wonPerUnit": 230}`)은 지어냈다. 인증도 없다.
- 요율 조회에 실패하면 이유와 상관없이 503이다. 다시 시도하거나 예전 요율을 쓰지 않는다.
- 연결 1초, 응답 2초의 시간 제한은 임의로 정했다.
- 견적 수량은 1,000,000개까지다. 견적은 재고 이동과 연결되지 않고, 유효 기간과 창고의 존재 여부도 확인하지 않는다.
