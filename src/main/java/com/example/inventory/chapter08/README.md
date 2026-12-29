# 8장 경계 간 매핑하기: 창고 정보 수정

『만들면서 배우는 클린 아키텍처』(1판) 8장의 네 가지 매핑 전략을 같은 기능으로 구현하고 비용을 비교한다.
기능은 "창고 정보 수정" 하나다. 폐쇄된 창고는 수정할 수 없다는 규칙이 있다.

## 실행

Java 21만 있으면 된다. 저장소 루트에서 실행한다.

```bash
./gradlew test --tests '*chapter08*'
./gradlew bootRun -Pchapter=08
curl -X PUT localhost:8080/twoway/warehouses/SEOUL-1 \
  -H 'Content-Type: application/json' -d '{"name": "서울 제2센터", "alias": "본점"}'
```

주소의 `twoway`를 `nomapping`, `full`, `oneway`로 바꿔도 응답은 같다. `UpdateWarehouseContractTest`가 네 전략에 같은 테스트를 돌린다.

## 필드 하나를 추가하는 비용

네 전략을 모두 만든 뒤 별칭(`alias`)을 추가하면서, 전략마다 커밋을 나눠 고친 파일을 셌다.

| 전략 | 고친 파일 | 고친 곳 | 커밋 |
| --- | --- | --- | --- |
| 매핑하지 않기 | 3 | Request, 도메인 값 객체, View | [470d9ec](https://github.com/Olga201207/hexagonal_architecture/commit/470d9ec) |
| 양방향 | 5 | Request, Response, 도메인 값 객체, 엔티티, 매퍼 | [0f94d72](https://github.com/Olga201207/hexagonal_architecture/commit/0f94d72) |
| 단방향 | 7 | Request, Response, 도메인 값 객체, 도메인 모델, 상태 인터페이스, 엔티티, 어댑터 | [1018e67](https://github.com/Olga201207/hexagonal_architecture/commit/1018e67) |
| 완전 | 8 | Request, Response, Command, Result, 서비스, 도메인 값 객체, 엔티티, 매퍼 | [844d47f](https://github.com/Olga201207/hexagonal_architecture/commit/844d47f) |

컬럼을 더하는 마이그레이션 1개는 모두에게 필요해서 뺐고, 테스트 파일도 뺐다.

숫자는 이 코드의 구조에서 나온 값이다. 예를 들어 완전 매핑의 Command가 이름과 별칭 대신 `WarehouseProfile`을 담으면 Command와 서비스를 고치지 않아 6개가 된다.
파일 수가 적은 전략이 늘 좋은 것도 아니다. 이 표는 모든 계층에 필요한 필드의 비용만 보여 준다. 한 계층에만 필요한 변경은 모델이 나뉘어 있을수록 다른 계층으로 번지지 않는다.

## 구조

```
chapter08
├── nomapping, twoway, full, oneway   전략별로 완결된 헥사고날 구조. 서로 의존하지 않는다
└── shared                            업무 예외, 예외 응답, 창고 코드 형식
```

전략을 나눠 세려고 비슷한 코드를 일부러 반복했다. 실제 프로젝트에서 따라 할 부분이 아니다.
창고 식별자는 4장의 `WarehouseId`를 쓴다.

| 전략 | 볼 파일 | 드러나는 점 |
| --- | --- | --- |
| 매핑하지 않기 | `nomapping/domain/Warehouse` | `@Entity`가 도메인 모델이다. 기본 생성자처럼 JPA가 요구하는 모양이 들어오고, 서비스에 저장 호출이 없어 변경 감지를 알아야 읽힌다 |
| 양방향 | `twoway/.../WarehousePersistenceMapper` | 도메인은 JPA를 모른다. 대신 웹이 도메인 모델을 받는다 |
| 완전 | `full/application/port/in` | 웹도 도메인 모델을 모른다. 작업이 늘 때마다 Command와 Result가 는다 |
| 단방향 | `oneway/domain/WarehouseState` | 엔티티가 변환 없이 나가지만, 규칙을 실행하려면 도메인 모델로 옮겨야 한다 |

"매핑하지 않기"도 웹에는 엔티티 대신 `WarehouseView`를 내보낸다. 이 경계들은 `MappingBoundaryTest`가 검사한다.

## 단방향에는 지연 로딩 문제가 남는다

어댑터가 돌려준 `WarehouseState`는 실제로는 JPA 엔티티다. 트랜잭션이 끝난 뒤 `zones()`를 부르면 `LazyInitializationException`이 난다.
인터페이스만 보는 쪽은 이 사실을 알 수 없다. `LazyLoadingTest`가 이 실패와, 트랜잭션 안에서 도메인 모델로 옮기면 해결되는 것을 함께 보여 준다.

## MapStruct

완전 매핑의 Result → Response 변환 하나를 `UpdateWarehouseResponseMapper`로 바꿨다. 위의 파일 수는 바꾸기 전에 셌다.

- `unmappedTargetPolicy = ERROR`라서 응답에 채우지 못한 필드가 있으면 컴파일이 실패한다. `UnmappedFieldTest`가 매퍼를 직접 컴파일해 확인한다.
- 반대로 Result에만 있고 Response에 없는 필드는 알려 주지 않는다. 같은 테스트에서 확인한다.
- 생성자로 값을 모두 넘기는 손 매퍼도 빠진 필드는 컴파일 오류가 된다. MapStruct가 더 막아 주는 것은 이름과 별칭처럼 타입이 같은 값의 순서를 바꿔 넣는 실수다.
- 이름으로 짝을 짓기 때문에 `record`나 `getX()`가 있는 클래스에 맞는다. 도메인의 `profile()` 같은 메서드는 속성으로 보지 않으므로 영속성 매퍼는 손으로 둔다.

## 무엇을 고를까

경계마다 단순한 것으로 시작하고, 불편해질 때 바꾼다.

| 상황 | 전략 | 이 저장소의 예 |
| --- | --- | --- |
| 상태를 바꾸는 요청이 들어올 때 | 완전 | [5장](../chapter05/README.md)의 재고 이동 Request → Command → Result → Response |
| 규칙이 있는 모델을 저장할 때 | 양방향 | [6장](../chapter06/README.md)의 `Stock`과 `StockJpaEntity` |
| 규칙이 거의 없는 모델을 저장할 때 | 매핑하지 않기 | 이 장의 창고 |
| 화면에 보여 줄 목록을 읽을 때 | 조회 전용 `record` | [6장](../chapter06/README.md)의 `StockSummary` |

단방향은 이 표에 없다. 조회라면 조회 전용 `record`가 변환도 지연 로딩 문제도 없이 같은 일을 한다.

## 추측해서 정한 것

확인받지 않고 정했다. 실제로 쓸 때는 업무 담당자에게 먼저 물어본다.

- **재고 이동 대신 창고 정보 수정을 예로 썼다.** 재고 이동은 완전 매핑과 양방향 매핑이 5장과 6장에 이미 있고, 규칙이 단순해야 전략의 차이만 보이기 때문이다.
- **폐쇄된 창고는 이름도 바꿀 수 없다.** 문을 닫은 창고의 기록은 그대로 남긴다고 보았다.
- **이름은 100자, 별칭은 30자까지다.** 이름은 6장 테이블의 길이를 따랐고, 별칭은 화면에 짧게 보일 이름으로 보고 정했다.
- **별칭을 빼고 보내면 지운다.** `PUT`은 전체를 바꾸는 요청으로 보았다.
- **두 사람이 동시에 고치면 나중 것이 남는다.** 창고 정보는 드물게 바뀐다고 보고 충돌 검사를 넣지 않았다.
- **DB는 H2다.** 매핑 비교는 DB 종류와 관계가 없다. MySQL의 동작은 6장이 다룬다.
