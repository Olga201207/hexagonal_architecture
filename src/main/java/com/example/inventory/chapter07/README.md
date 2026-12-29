# 7장 아키텍처 요소 테스트하기: 재고 실사

무엇을 어떤 테스트로 확인할지 정리한 장이다. 4, 5, 6, 9장에 이미 있는 테스트는 다시 만들지 않고 아래 표에서 연결한다.
이 장에서는 빠져 있던 네 가지를 더했다: 픽스처, 페이크와 Mockito 비교, 진짜 HTTP로 하는 외부 API 테스트, 단위와 통합 테스트의 분리 실행.

예제 기능은 재고 실사다. 창고에서 직접 센 수량을 장부에 반영하되, 차이가 장부 수량의 10%를 넘으면 고치지 않고 다시 세야 한다고 알린다.

## 실행

Java 21이 필요하다. 저장소 루트에서 실행한다.

```bash
./gradlew unitTest          # 모든 장의 단위 테스트. Docker가 필요 없다
./gradlew integrationTest   # 모든 장의 통합 테스트. Docker가 필요하다
./gradlew test --tests '*chapter07*'
```

이 장에는 웹과 DB 어댑터가 없어 실행할 애플리케이션이 없다.

## 무엇을 어떤 테스트로 확인하는가

| 대상 | 테스트 | 확인하는 것 | 예제 |
| --- | --- | --- | --- |
| 도메인 | 단위 | 규칙과 경계값 | 7장 [`CountedStockTest`](../../../../../../test/java/com/example/inventory/chapter07/domain/CountedStockTest.java), 4장 [`StockTest`](../../../../../../test/java/com/example/inventory/chapter04/domain/StockTest.java) |
| 유스케이스 | 단위 | 흐름과 저장 결과 | 7장 [`StockCountWithFakeTest`](../../../../../../test/java/com/example/inventory/chapter07/application/service/StockCountWithFakeTest.java), 4장 [`TransferStockServiceTest`](../../../../../../test/java/com/example/inventory/chapter04/application/service/TransferStockServiceTest.java) |
| 웹 어댑터 | 통합 | 요청 변환, 입력 검증, 상태 코드 | 5장 [`TransferStockControllerTest`](../../../../../../test/java/com/example/inventory/chapter05/adapter/in/web/TransferStockControllerTest.java) |
| DB 어댑터 | 통합 | 쿼리와 엔티티 변환, 실제 MySQL | 6장 [`PersistenceAdapterTest`](../../../../../../test/java/com/example/inventory/chapter06/adapter/out/persistence/PersistenceAdapterTest.java) |
| 외부 API 어댑터 | 통합 | 시간 제한, 끊어진 연결 | 7장 [`CarrierApiOverHttpTest`](../../../../../../test/java/com/example/inventory/chapter07/external/CarrierApiOverHttpTest.java) |
| 주요 사용자 경로 | 시스템 | 앱 전체의 연결 | 9장 [`Chapter09ApplicationTest`](../../../../../../test/java/com/example/inventory/chapter09/Chapter09ApplicationTest.java) |

## 페이크와 Mockito 비교

페이크는 실제로 저장하고 읽는 간단한 메모리 구현이고, Mockito는 "이 메서드를 부르면 이 값을 준다"고 미리 정해 둔 대역이다.
같은 규칙 세 개를 두 방식으로 썼다. 그다음 서비스를 SKU마다 읽고 저장하던 방식(`OneByOneStockCountService`)에서
한꺼번에 읽고 저장하는 방식(`BulkStockCountService`)으로 바꿔 같은 테스트를 다시 돌렸다. 두 서비스의 결과는 같다.

| 바꾼 것 | 페이크 테스트 | Mockito 테스트 |
| --- | --- | --- |
| 결과는 같고 포트를 부르는 방법만 바꿈 | 3개 모두 통과 | 3개 모두 실패 |
| 저장을 빠뜨린 버그를 넣음 | 잡는다 | 잡는다 |

이 비교는 [`RefactoringComparisonTest`](../../../../../../test/java/com/example/inventory/chapter07/application/service/RefactoringComparisonTest.java)로 고정되어 있어 빌드할 때마다 확인된다.
Mockito 테스트가 실패한 이유는 버그가 아니라, 새로 부르게 된 `findAllByIdForUpdate`의 응답을 정해 두지 않았기 때문이다.

고르는 기준은 이렇다.

- **페이크**: 저장소처럼 상태가 남는 포트. 여러 테스트가 함께 쓰면 만드는 비용도 줄어든다.
- **Mockito**: 5장 웹 테스트처럼 정해진 응답만 필요할 때, 또는 알림 발송처럼 호출 자체가 결과일 때.

페이크는 락, 롤백, 유일 제약을 흉내 내지 않는다. 실제 DB와 다르게 동작할 수 있는 부분은 6장처럼 MySQL로 확인해야 한다.

## 픽스처

`CountedStockFixture`는 테스트용 재고를 만든다. 테스트에는 `stock().onHand(100).build()`처럼 관심 있는 값만 남고, 생성 방법이 바뀌어도 한 곳만 고치면 된다.

## 외부 API를 진짜 HTTP로 부르는 이유

9장의 단위 테스트가 쓰는 `MockRestServiceServer`는 통신을 하지 않아서 시간 제한이 실제로 걸리는지 알 수 없다.
이 장에서는 WireMock(정한 대로 응답하는 가짜 HTTP 서버)을 띄우고 9장의 설정과 어댑터를 그대로 부른다.
응답이 늦을 때, 본문이 조금씩 올 때, 연결이 끊길 때 모두 `FreightRateUnavailableException`으로 바뀌는지 확인한다.

## 단위와 통합 테스트를 나누는 기준

스프링 컨텍스트, Docker, 실제 HTTP, 별도 Gradle 빌드 중 하나라도 쓰면 `@Tag("integration")`을 붙인다. 그래서 앞 장의 테스트 14개에도 태그를 붙였다. 테스트 내용은 바꾸지 않았다.

- 태그를 빠뜨리면 느린 테스트가 `unitTest`에 섞인다. [`IntegrationTagTest`](../../../../../../test/java/com/example/inventory/chapter07/architecture/IntegrationTagTest.java)가 스프링 테스트 지원이나 Testcontainers를 쓰면서 태그가 없는 클래스를 찾아 빌드를 실패시킨다. WireMock이나 별도 Gradle 빌드만 쓰는 테스트는 찾지 못하므로 직접 붙여야 한다.
- `./gradlew build`와 CI는 지금처럼 모든 테스트를 실행한다. `unitTest`는 코드를 고치면서 빨리 확인할 때 쓴다.

## 책에 있는 것과 더한 것

| 내용 | 출처 |
| --- | --- |
| 대상별로 테스트를 나누는 기준, 픽스처, 호출 여부를 검증하면 구현에 묶인다는 경고 | 책 7장 |
| 페이크와 Mockito 비교, WireMock, 태그로 나눠 실행하기 | 정리 노트 |
| 비교 결과를 테스트로 고정하기, 태그 누락 검사 | 현업에서 쓰기 좋게 더함 |

## 추측해서 정한 것

확인받지 않고 정한 것이다. 실제 도메인에 적용할 때 먼저 확인한다.

- 자동으로 고치는 한도는 장부 수량의 10%이고, 정확히 10%까지 고친다. 장부가 10개보다 적으면 하나만 달라도 다시 세야 한다.
- 다시 세야 하는 SKU가 있어도 나머지는 고친다. 취급하지 않는 SKU가 섞이면 전부 거절한다.
- 누가 언제 얼마나 고쳤는지는 남기지 않는다. 실제 업무라면 조정 이력이 필요하다.
- 실사하는 동안 들어오고 나간 수량은 고려하지 않는다.
