# 10장 아키텍처 경계 강제하기: 재고와 보충 발주

경계를 사람의 주의력 대신 도구로 지키는 예제다. 잘못된 의존이 컴파일, 테스트, CI 중 어디에서 막히는지 보여 준다.

## 실행

Java 21이 필요하다. 저장소 루트에서 실행한다. 이 장의 테스트에는 Docker가 필요 없다.

```bash
./gradlew test --tests '*chapter10*'               # 10장 테스트
./gradlew test --tests '*AllChaptersBoundaryTest'  # 모든 장의 계층 검사만
```

웹 API는 없다. 동작은 `ReplenishmentFlowTest`에서 확인한다.

## 어디에서 막히는가

| 방법 | 막히는 시점 | 이 저장소의 예 | 막지 못하는 것 |
| --- | --- | --- | --- |
| 접근 제한자 | 컴파일 | 서비스와 어댑터가 package-private | 포트와 도메인은 다른 패키지에서 써야 해서 `public`이다 |
| ArchUnit | 테스트 | `BoundaryRules` | 테스트를 실행하지 않으면 모른다 |
| 빌드 모듈 | 컴파일 | `ModuleBoundaryTest`가 만드는 `core`, `adapter` | 같은 모듈 안의 잘못된 의존 |
| CI | PR | `.github/workflows/build.yml` | 병합 차단을 켜지 않으면 실패한 PR도 병합된다 |

ArchUnit은 컴파일된 클래스를 읽어 "이 패키지는 저 패키지를 쓰지 않는다" 같은 규칙을 JUnit 테스트로 검사하는 라이브러리다.

## 책에 있는 것과 더한 것

| 내용 | 출처 |
| --- | --- |
| 접근 제한자, ArchUnit, 빌드 모듈 | 책 10장의 세 방법 |
| 두 기능의 순환을 이벤트로 끊기, CI | 정리 노트의 예제 목록 |
| 모든 장을 한 번에 검사하기, 기능 사이에 공개한 것만 쓰게 하기 | 현업에서 쓰기 좋게 더함 |

## ArchUnit 규칙

3장의 `HexagonalRules`는 3장 하나를 세밀하게 검사한다. 이 장은 겹치지 않도록 두 가지만 다룬다.

- `AllChaptersBoundaryTest`: 모든 장에 공통인 계층 방향과, `domain`이 스프링과 JPA를 모른다는 규칙. 새 장도 자동으로 검사한다.
- `FeatureBoundaryTest`: 재고와 보충 발주가 서로 의존하지 않고, 보충 발주는 재고가 공개한 인커밍 포트와 이벤트만 쓴다는 규칙.

8장의 `nomapping`은 도메인 모델을 JPA 엔티티로 쓰는 전략이라 기술 규칙에서만 뺐다. 예외는 `BoundaryRules` 한 곳에 적는다.

`BoundaryRulesDetectViolationTest`는 `com.example.violation.chapter10`의 일부러 어긴 코드를 각 규칙이 찾아내는지 검사한다. 규칙이 잘못 쓰여 늘 통과하는 일을 막는다.

## 순환을 이벤트로 끊기

재고가 부족하면 보충을 발주하고, 발주한 물건이 오면 재고를 늘린다. 서로 직접 부르면 순환이 생긴다.

```
끊기 전   stock ──발주 요청──▶ replenishment
          stock ◀──입고─────── replenishment

끊은 뒤   stock ──▶ StockRanLow 이벤트 (stock이 소유)
          replenishment ──▶ StockRanLow, ReceiveStockUseCase
```

끊은 뒤에는 `replenishment`만 `stock`을 안다. `stock`은 "부족해졌다"는 사실만 알리고 누가 듣는지 모른다.
끊기 전의 모습은 `StockCallingReplenishment`와 `ReplenishmentCallingStock`에 남겨 두었다.

이벤트는 출고와 같은 트랜잭션에서 바로 처리된다. 발주가 누락되지 않는 대신, 발주 저장이 실패하면 출고도 취소된다.
외부 시스템에 발주하게 되면 이벤트를 DB에 먼저 기록하고 나중에 보내는 아웃박스 방식으로 바꾼다.

## 모듈로 나누기

저장소는 Gradle 프로젝트 하나로 유지한다. 대신 `ModuleBoundaryTest`가 이 장의 소스를 두 모듈로 나눠 따로 컴파일한다. 빌드 파일은 `src/test/resources/chapter10/modules`에 있다.

| 모듈 | 담는 것 | 쓸 수 있는 것 |
| --- | --- | --- |
| `core` | `domain`, `application`, 4장의 값 객체 | 스프링의 빈 등록과 트랜잭션 |
| `adapter` | `adapter` | `core`, JPA |

테스트는 `core`에서 어댑터나 JPA를 import하면 컴파일 오류가 나는 것까지 확인한다.
실제 프로젝트에서는 이 두 `build.gradle`을 바로 쓰고, 소스를 모듈 디렉터리로 옮긴다.

## CI

CI는 PR을 올릴 때마다 서버가 빌드와 테스트를 대신 실행하는 것이다. 여기서는 GitHub Actions를 쓴다.
PR과 `main`에서 `./gradlew build`로 모든 장을 검사하고, 실패하면 테스트 보고서를 실행 결과에 첨부한다.

실패한 PR의 병합까지 막으려면 저장소 설정이 필요하다. 코드로는 켤 수 없다.

1. 저장소의 Settings → Rules → Rulesets에서 New branch ruleset을 만든다.
2. Enforcement status를 Active로 하고, 대상 브랜치에 Default branch를 넣는다.
3. Require status checks to pass를 켜고 `build`를 추가한다.

## 더 큰 프로젝트에서

- **이미 위반이 많을 때**: ArchUnit의 `FreezingArchRule`로 지금의 위반을 기록해 두고 새 위반만 막는다.
- **기능이 많을 때**: Spring Modulith를 검토한다. 기능 사이의 순환과 비공개 코드 사용을 규칙을 직접 쓰지 않고 검사한다.

## 추측해서 정한 것

확인받지 않고 정했다. 실제로 쓸 때는 업무 담당자에게 먼저 물어본다.

- **보충 발주를 두 번째 기능으로 골랐다.** 재고와 서로 부를 이유가 있어 순환이 자연스럽게 생긴다.
- **재고가 재주문점과 같아져도 부족으로 본다.** 다음 출고를 기다리면 늦다고 보았다.
- **재주문점의 두 배까지 채운다.** 계산이 단순해서 골랐다. 실제로는 납기와 판매 속도로 정한다.
- **입고 전인 발주는 재고마다 하나다.** 부족한 동안 출고할 때마다 발주가 쌓이지 않게 했다. 물건이 오는 동안 재고가 더 줄면, 입고한 뒤에도 재주문점 이하일 수 있고 다음 출고 때 다시 발주한다.
- **발주는 전량이 한 번에 입고된다.** 나눠서 들어오는 경우는 다루지 않는다.
- **동시에 출고하면 늦은 요청이 실패한다.** `@Version`이 막으며, 재시도는 넣지 않았다. 잠금을 쓰는 방식은 6장이 다룬다.
