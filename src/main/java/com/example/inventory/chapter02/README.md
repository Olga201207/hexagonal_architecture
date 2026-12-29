# 2장 의존성 역전하기: 수요 예측으로 보충 수량 추천

외부 API에 의존하던 업무 규칙을, API를 몰라도 되도록 의존 방향을 뒤집는 예제다.
수요 예측 API에서 앞으로 팔릴 수량을 받아, 창고에 얼마나 채울지 추천한다.

## 실행

Java 21이 필요하다. Docker와 실제 API는 필요 없다. 저장소 루트에서 실행한다.

```bash
./gradlew test --tests '*chapter02*'                           # 2장 테스트
./gradlew test --tests '*chapter02*DependencyDirectionTest'    # 의존 방향 비교만
```

실행할 수 있는 앱과 웹 API는 없다. 환경에 따라 구현을 골라 스프링에 등록하는 방법은 [9장](../chapter09/README.md)이 다룬다.

## 네 단계로 보는 의존 방향

화살표는 import 방향이다. 앞의 세 단계는 일부러 잘못 만든 코드라서 테스트 소스의 `com.example.violation.chapter02`에 있다.

| 단계 | 의존 방향 | 결과 |
| --- | --- | --- |
| `direct` 역전 전 | `domain` → `adapter` | 도메인이 API 클라이언트와 응답 모양을 안다 |
| `modelmoved` 모델만 도메인으로 옮김 | `domain` ⇄ `adapter` | 클라이언트도 도메인을 알게 되어 순환이 생긴다 |
| `interfaceoutside` 인터페이스를 구현 옆에 둠 | `domain` → `adapter` | 인터페이스가 있어도 방향은 그대로다 |
| `chapter02` 역전 후 | `application` ← `adapter` | 안쪽은 어댑터를 모른다 |

`DependencyDirectionTest`가 네 단계에 같은 규칙을 적용해, 앞의 세 단계가 걸리고 마지막만 통과하는 것을 확인한다.
세 번째 단계는 `XxxService`와 `XxxServiceImpl`을 나란히 두는 것과 같다. 방향을 바꾸는 것은 인터페이스의 유무가 아니라 위치다.

## 구조

```
com.example.inventory.chapter02
├── domain                    ReorderAdvice (보충 수량 계산), DemandForecast
├── application
│   ├── port/in               AdviseReorderUseCase, AdviseReorderCommand
│   ├── port/out              LoadDemandForecastPort      ← 뒤집는 지점
│   └── service               AdviseReorderService
└── adapter/out/forecast      ForecastApiAdapter          외부 API를 아는 유일한 클래스
```

- **서비스가 포트를 부르고, 도메인에는 값만 넘긴다.** `ReorderAdvice`는 예측이 어디서 왔는지 모른다.
- **외부 응답의 모양은 어댑터 밖으로 나가지 않는다.** 응답 클래스가 `private`이라 다른 곳에서 쓰면 컴파일되지 않는다.
- **예외도 바꿔서 내보낸다.** 통신 실패와 쓸 수 없는 응답은 모두 `DemandForecastUnavailableException`이 된다.

수량, 품목, 창고 코드는 4장의 값 객체를 그대로 쓴다.

## 가짜 구현으로 바꾸기

`FakeDemandForecast`는 외부 API 대신 끼우는 가짜 구현이다. `AdviseReorderService`를 고치지 않고 바꿔 끼운다.

- `BeforeAndAfterTest`: 같은 계산을 확인할 때, 역전 전에는 HTTP 응답까지 흉내 내야 하고 역전 후에는 람다 한 줄이면 된다.
- `LoadDemandForecastPortContract`: 진짜와 가짜가 함께 통과해야 하는 공통 테스트다. 가짜가 진짜와 다르게 동작하면 가짜로 한 테스트를 믿을 수 없다.

## 책에 있는 것과 더한 것

| 내용 | 출처 |
| --- | --- |
| 의존성 역전, 모델만 옮기면 순환이 생기고 인터페이스로 풀린다는 과정 | 책 2장. 책은 영속성 계층으로, 여기서는 외부 API로 보여 준다 |
| 역전 전후의 구조 검사, 외부 API 포트, 구현 교체 | 정리 노트의 예제 목록. 노트의 환율 대신 수요 예측을 썼다 |
| 인터페이스를 바깥에 둔 잘못된 예 | 정리 노트의 "현업 방식과 다른 점" |
| 진짜와 가짜의 공통 테스트, 빠지거나 음수인 예측을 거부하기 | 현업에서 쓰기 좋게 더함 |

## 언제 뒤집는가

모든 클래스에 인터페이스를 두지 않는다. 회사나 제품이 바뀔 수 있고 테스트에서 부르기 어려운 경계에 먼저 쓴다.
이 예제에서도 인터페이스는 유스케이스와 예측 포트 둘뿐이고, 도메인 계산에는 없다.

## 추측해서 정한 것

확인받지 않고 정했다. 실제로 쓸 때는 업무 담당자에게 먼저 물어본다.

- **예측 API의 모양은 지어냈다.** 하루 단위 소수 예측을 날짜 수만큼 돌려준다고 보았다.
- **안전 재고는 예상 수요의 20%다.** 예측보다 더 팔릴 때를 대비한 여유분이다. 실제로는 예측 오차와 납기로 정한다.
- **소수는 합계에서 한 번 올림한다.** 모자라는 것보다 조금 남는 편이 낫다고 보았다.
- **예측 기간은 1~90일이다.** 하루라도 빠진 응답은 수요를 적게 잡게 되므로 쓰지 않는다.
- **예측을 못 가져오면 추천하지 않는다.** 지난 판매량으로 대신 계산하지 않는다.
- **현재 재고는 요청하는 쪽이 넘긴다.** 의존성 역전에 집중하려고 뺐다. DB에서 읽는 방법은 6장에 있고, 오는 중인 발주도 빼지 않는다.
