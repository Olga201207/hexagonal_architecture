# 1장 계층형 아키텍처의 문제: 음수가 되는 재고

『만들면서 배우는 클린 아키텍처』(1판) 1장의 문제를 재고 이동 도메인으로 재현하고, 계층형을 유지한 채 고친다.
`layered`는 일부러 문제를 남긴 코드이므로 따라 쓰지 않는다. 참고할 코드는 `improved`이고, 규칙이 더 복잡하면 아래의 헥사고날 코드로 넘어간다.

## 실행

Java 21만 있으면 된다. 저장소 루트에서 실행한다.

```bash
./gradlew test --tests '*chapter01*'
./gradlew bootRun -Pchapter=01
```

서울 창고에 3개가 있는 상태로 시작한다. 5개를 폐기해 본다.

```bash
curl -i -X POST localhost:8080/layered/stock-write-offs \
  -H 'Content-Type: application/json' -d '{"warehouseId": "SEOUL-1", "sku": "SKU-1", "quantity": 5}'
curl localhost:8080/layered/stocks/SEOUL-1/SKU-1
```

204로 받아들이고 재고는 `-2`가 된다. 주소의 `layered`를 `improved`로 바꾸면 409로 거절하고 재고는 `3`으로 남는다.

## 구조

```
chapter01
├── layered     web → service → persistence. 서비스 하나에 모든 기능이 있고, 웹이 persistence를 바로 부르기도 한다
├── improved    web → service → persistence. 기능마다 서비스가 하나이고, 수량 규칙은 Stock에 있다
└── shared      두 구현이 함께 쓰는 요청, 응답, 예외
```

## 문제와 개선

| 책이 말하는 문제 | `layered`에서 볼 곳 | `improved`에서 바꾼 것 | 확인하는 테스트 |
| --- | --- | --- | --- |
| DB 중심 설계 | `StockEntity`에 getter와 setter만 있고 규칙은 서비스에 흩어져 있다. `writeOff`가 검사를 빠뜨려 음수가 된다 | `Stock.remove`가 검사한다. setter가 없어 이 검사를 피할 수 없다 | [`StockServiceTest`](../../../../../../test/java/com/example/inventory/chapter01/layered/service/StockServiceTest.java), [`StockTest`](../../../../../../test/java/com/example/inventory/chapter01/improved/persistence/StockTest.java) |
| 지름길 | `StockController`의 조회가 리포지토리를 바로 부르고 품절 여부도 직접 판단한다. 재고가 `-2`여도 "품절 아님"으로 답한다 | `GetStockService`를 거치고 품절은 `Stock`이 판단한다 | [`LayerSkippingTest`](../../../../../../test/java/com/example/inventory/chapter01/architecture/LayerSkippingTest.java) |
| 어려운 테스트 | 이동 요청만 테스트해도 리포지토리 대역까지 2개가 필요하다 | 서비스 대역 1개면 된다 | [`StockControllerTest`](../../../../../../test/java/com/example/inventory/chapter01/layered/web/StockControllerTest.java), [`TransferStockControllerTest`](../../../../../../test/java/com/example/inventory/chapter01/improved/web/TransferStockControllerTest.java) |
| 숨은 유스케이스, 어려운 동시 작업 | 이동, 입고, 폐기가 모두 `StockService`에 있다 | 기능마다 클래스가 있어 이름으로 찾고 따로 고친다 | 테스트로 확인하지 않는다 |

[`LayeredAndImprovedComparisonTest`](../../../../../../test/java/com/example/inventory/chapter01/LayeredAndImprovedComparisonTest.java)는 두 구현에 같은 요청을 보낸다. 보유 수량 안에서는 결과가 같고, 보유 수량보다 많이 폐기할 때만 갈린다.

## 개선판에도 남는 문제

`improved`도 계층형이다. 수량 규칙이 있는 `Stock`이 JPA 엔티티이고 `persistence`에 있어, 서비스와 규칙이 모두 JPA에 의존한다.
다음 장들은 이 방향을 뒤집는다.

| 이 장의 코드 | 헥사고날 코드 | 달라지는 것 |
| --- | --- | --- |
| `improved/persistence/Stock` | [4장](../chapter04/README.md) `domain/Stock` | 규칙이 JPA를 모른다 |
| `improved/service/TransferStockService` | [4장](../chapter04/README.md) `TransferStockService` | 리포지토리 대신 포트(필요한 기능만 적은 인터페이스)에 의존한다. 같은 요청이 두 번 와도 한 번만 처리한다 |
| `improved/web/TransferStockController` | [5장](../chapter05/README.md) `TransferStockController` | 서비스 클래스 대신 유스케이스 인터페이스를 부른다 |
| `improved/persistence/StockRepository` | [6장](../chapter06/README.md) `StockPersistenceAdapter` | JPA 엔티티와 도메인 모델을 나누고, 동시 요청을 MySQL로 확인한다 |
| 스프링이 자동으로 연결 | [9장](../chapter09/README.md) 모듈 설정 | 유스케이스, 웹, DB의 연결을 설정 코드로 드러낸다 |

규칙이 적은 기능이라면 `improved`에서 멈춰도 된다. 변환 코드와 포트가 없어 파일이 적다.

## 10장의 구조 검사

[10장](../chapter10/README.md)의 검사는 `domain`, `application`, `adapter`라는 패키지 이름을 기준으로 한다.
이 장은 계층형이라 `web`, `service`, `persistence`를 쓰므로 그 검사에 걸리지 않고, 예외도 추가하지 않았다.
걸리지 않는다는 것이 안전하다는 뜻은 아니어서, 계층형에 맞는 규칙은 `LayerSkippingTest`에 따로 두었다. 웹이 `persistence`를 바로 부르면 안 된다는 규칙에 `improved`는 통과하고 `layered`는 걸린다.

## 책에 있는 것과 더한 것

| 내용 | 출처 |
| --- | --- |
| 계층형이 무너지는 다섯 가지 문제, 기능 하나만 맡는 작은 서비스 | 책 1장 |
| 음수 재현 테스트, 대역 수 비교, JPA 엔티티에 규칙을 두고 setter를 없애는 절충, ArchUnit(패키지 의존을 검사하는 테스트 도구) 사용 | 정리 노트 |
| 품절 오답, 두 구현에 같은 요청을 보내는 비교 테스트, `@Version`(같은 재고를 동시에 고치면 나중 것을 실패시키는 JPA 기능) | 현업에서 쓰기 좋게 더함 |

## 추측해서 정한 것

확인받지 않고 정했다. 실제로 쓸 때는 업무 담당자에게 먼저 물어본다.

- **장부보다 많이 폐기하면 거절한다.** 실물이 장부보다 많을 수도 있지만, 그때는 [7장](../chapter07/README.md)의 재고 실사로 장부를 먼저 고친다고 보았다.
- **조회는 규칙이 없어도 서비스를 거친다.** 단순 조회는 바로 읽는 방식도 현업에서 쓰지만, 여기서는 품절 판단이 있어 거치게 했다.
- **동시에 고치다 실패한 요청은 500으로 나간다.** 재시도나 잠금은 6장이 다루므로 여기서는 처리하지 않았다.
- **DB는 H2다.** 이 장의 문제는 DB 종류와 관계가 없다.
