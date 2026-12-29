# 5장 웹 어댑터: 창고 간 재고 이동 API

웹 어댑터는 HTTP와 유스케이스 사이의 번역기다. 이 예제는 요청을 커맨드로, 결과와 예외를 HTTP 응답으로 바꾸는 부분만 다룬다.
『만들면서 배우는 클린 아키텍처』 5장의 개념을 책과 다른 도메인으로 새로 작성했다.

## 실행

```bash
./gradlew test --tests '*chapter05*'
```

유스케이스와 도메인은 `chapter04`의 것을 그대로 쓰고, 테스트에서는 인커밍 포트를 목으로 대신한다.
4장의 아웃고잉 포트 구현체가 아직 없어 `bootRun -Pchapter=05`로는 뜨지 않는다.

## API

| 요청 | 성공 | 컨트롤러 |
| --- | --- | --- |
| `POST /stock-transfers` (`Idempotency-Key` 헤더 필수) | 201 | `TransferStockController` |
| `GET /warehouses/{warehouseId}/stocks/{sku}` | 200 | `GetStockController` |

```json
{"fromWarehouseId": "SEOUL-1", "toWarehouseId": "BUSAN-1", "sku": "SKU-1", "quantity": 10}
```

오류는 모두 `application/problem+json`이다.

| 상황 | 상태 | `type` | 추가 필드 |
| --- | --- | --- | --- |
| 값이 빠졌거나 형식이 틀림 | 400 | `/problems/invalid-request` | `errors[].field`, `errors[].message` |
| 출발 창고와 도착 창고가 같음 | 400 | `/problems/invalid-request` | |
| 깨진 JSON, 소수 수량, 헤더 없음 | 400 | 스프링 기본값 | |
| 재고가 없음 | 404 | `/problems/stock-not-found` | |
| 재고 부족 | 409 | `/problems/insufficient-stock` | `requested`, `onHand` |
| 같은 멱등키를 다른 내용에 사용 | 422 | `/problems/idempotency-key-conflict` | |
| 예상하지 못한 예외 | 500 | `/problems/internal-error` | |

## 구조

```text
com.example.inventory
├── chapter05.adapter.in.web        컨트롤러, Request, Response, 예외 변환 (모두 package-private)
├── chapter04.application.port.in   유스케이스 인터페이스, Command, Result, 조회 포트
└── chapter04.domain                값 객체와 업무 예외
```

## 설계에서 볼 것

- **검증을 세 곳으로 나눈다.** 형식은 Request, 유스케이스를 실행할 수 있는 값인지는 Command, 현재 재고가 필요한 규칙은 도메인이 맡는다. Command의 검증 덕분에 컨슈머나 스케줄러가 호출해도 잘못된 값이 막힌다.
- **상태 코드는 웹 어댑터만 안다.** 도메인은 `InsufficientStockException`을 던질 뿐이고, `WebExceptionHandler`가 409로 정한다.
- **`IllegalArgumentException`을 통째로 400으로 바꾸지 않는다.** 서버 버그가 클라이언트 잘못으로 보이기 때문이다. `InvalidCommandException`만 400이고 나머지는 500이다.
- **검증 예외는 두 종류다.** 핸들러 파라미터에 `@Pattern` 같은 제약이 있으면 본문 오류까지 `HandlerMethodValidationException`으로 모이고, `@Valid` 본문만 있으면 `MethodArgumentNotValidException`이 난다. 둘을 같은 응답 모양으로 맞췄다.
- **소수 수량을 거절한다.** `application-chapter05.yml`에서 `accept-float-as-int`를 끄지 않으면 `1.5`가 `1`로 잘려 들어온다.
- **작업마다 컨트롤러를 나눈다.** 이동 테스트는 이동 포트만, 조회 테스트는 조회 포트만 목으로 만든다.

## 추측해서 정한 것

- 도메인(창고 간 재고 이동)은 제안 단계다.
- 재고 부족을 409로, 성공을 201로 정했다. 이동 내역 조회 API가 없어 `Location` 헤더는 넣지 않았다.
- 멱등키 충돌의 422는 IETF의 [Idempotency-Key 초안](https://datatracker.ietf.org/doc/draft-ietf-httpapi-idempotency-key-header/)을 참고했다. 아직 표준이 아니다.
- `type`의 `/problems/...`는 식별자일 뿐이고 문서 페이지는 없다.
- 인증과 권한 검사는 넣지 않았다.
