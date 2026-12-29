# 12장 아키텍처 스타일 결정하기: 재고 이동과 공지

『만들면서 배우는 클린 아키텍처』(1판) 12장은 앞 장의 구조를 어디에나 쓰지 말고 상황에 맞게 고르라고 말한다.
이 장에서는 한 앱 안에 규칙이 많은 재고 이동은 헥사고날로, 규칙이 없는 공지는 계층형으로 두고 비용을 비교한다.
**책 12장에는 코드 예제가 없다. 이 장의 코드, 측정, 고르는 순서는 모두 책에 없는 내용이다.**

## 어떤 스타일을 고를까

앱 전체가 아니라 기능(모듈)마다 위에서부터 묻는다.

| 질문 | 아니면 | 이 저장소의 예 |
| --- | --- | --- |
| 1. 틀리면 안 되는 판단이나 계산이 있는가? | 계층형 | 이 장의 공지 |
| 2. 그 규칙이 늘거나 자주 바뀌는가? | 계층형. 규칙은 서비스가 아니라 엔티티에 | [1장](../chapter01/README.md)의 `improved` |
| 3. 팀이 헥사고날을 다뤄 봤는가? | 작은 모듈 하나에 먼저 써 본다 | [3장](../chapter03/README.md)의 가장 작은 구조 |
| 모두 "예" | | 헥사고날. [4](../chapter04/README.md)·[5](../chapter05/README.md)·[6장](../chapter06/README.md)의 재고 이동 |

- 규칙은 적은데 외부 연동이 불안정하면, 계층형을 유지하고 그 연동만 인터페이스 뒤에 둔다. [2장](../chapter02/README.md)의 `LoadDemandForecastPort`가 그런 인터페이스의 예다.
- 규칙이 적다고 쉬운 기능은 아니다. 통계나 대용량 처리는 구조보다 쿼리와 성능을 먼저 설계한다.
- 고른 이유와 그만둘 조건을 남긴다. 예: [재고 이동](../../../../../../../docs/adr/0005-재고-이동은-헥사고날로-둔다.md), [공지](../../../../../../../docs/adr/0006-공지는-계층형으로-둔다.md)

## 비용 비교

같은 종류의 변경을 실제로 넣고 테스트를 통과시킨 뒤, 고치거나 새로 만든 파일을 셌다.

### 필드 하나: 메모를 입력받아 저장하고 응답에 담기

| 모듈 | 코드 파일 | 고친 곳 | 테스트 파일 | 변경 내용 |
| --- | --- | --- | --- | --- |
| 공지(계층형) | 4 | 입력, 출력, 서비스, 엔티티 | 2 | [patch](measurement/notice-memo.patch) |
| 재고 이동(헥사고날) | 8 | Request, Response, Command, Result, 서비스, 도메인 모델, 엔티티, 매퍼 | 5 | [patch](measurement/transfer-memo.patch) |

모두에게 필요한 DB 마이그레이션 1개는 뺐다.

### 규칙 하나

| 대상 | 규칙 | 코드 파일 | 규칙을 부르는 곳 | 규칙 테스트에 필요한 것 | 변경 내용 |
| --- | --- | --- | --- | --- | --- |
| 공지(계층형) | 만료된 공지는 고칠 수 없다 | 4 | 서비스 1곳 | 스프링, DB | [patch](measurement/notice-expired-rule.patch) |
| 1장 `layered` | 한 번에 1,000개까지만 줄인다 | 3 | 이동, 폐기 2곳 | 리포지토리 대역 | [patch](measurement/chapter01-layered-limit-rule.patch) |
| 1장 `improved` | 같음 | 3 | `Stock.remove` 1곳 | 없음 | [patch](measurement/chapter01-improved-limit-rule.patch) |
| 재고 이동(헥사고날) | 한 번에 1,000개까지만 내보낸다 | 4 | `Stock.ship` 1곳 | 없음 | [patch](measurement/transfer-limit-rule.patch) |

### 읽는 법

- **필드 추가는 계층형이 싸다.** 규칙 없는 기능에서는 이런 변경이 대부분이라 차이가 계속 쌓인다.
- **규칙 추가는 파일 수로 갈리지 않는다.** 차이는 규칙이 한곳에 있는지, 그 규칙만 따로 테스트할 수 있는지에서 난다. `layered`는 재고를 줄이는 기능이 늘 때마다 검사를 기억해서 불러야 한다.
- **규칙이 하나뿐이면 `improved`로 충분하다.** 이 측정에서는 헥사고날이 더 나은 점이 없다. 4장의 재고 이동은 멱등키(같은 요청을 알아보는 값)와 잠금 순서까지 다루며, 이 규칙들도 DB 없이 테스트한다. 헥사고날의 값어치는 이렇게 규칙이 쌓일 때 나온다.
- 숫자는 이 코드의 구조에서 나온 값이고, 변경도 종류마다 하나씩만 재 보았다. 다른 프로젝트에서는 최근 변경 몇 개로 직접 세어 본다.

patch는 커밋 `ec82293` 기준이고, 저장소 코드에는 반영하지 않았다. 직접 확인하려면 저장소 루트에서 실행한다.

```bash
git switch --detach ec82293
git apply --stat --apply <(git show main:src/main/java/com/example/inventory/chapter12/measurement/notice-memo.patch)
./gradlew test --tests '*chapter12*'
```

## 실행

Java 21만 있으면 된다. 저장소 루트에서 실행한다.

```bash
./gradlew test --tests '*chapter12*'
./gradlew bootRun -Pchapter=12
```

```bash
# 헥사고날: 서울에서 부산으로 30개 이동. 두 번 보내도 한 번만 움직인다.
curl -i localhost:8080/stock-transfers -H 'Content-Type: application/json' -H 'Idempotency-Key: move-1' \
  -d '{"fromWarehouseId": "SEOUL-1", "toWarehouseId": "BUSAN-1", "sku": "KB-87", "quantity": 30}'

# 계층형: 공지 등록과 조회
curl -i localhost:8080/notices -H 'Content-Type: application/json' \
  -d '{"title": "정기 점검", "body": "토요일 02시부터 04시까지", "expiresOn": "2999-12-31"}'
curl localhost:8080/notices
```

## 구조

```
chapter12
├── configuration   두 모듈을 한 앱으로 조립한다. 재고 이동은 4·5·6장의 코드를 고치지 않고 가져온다
├── notice          계층형. web → service → persistence
└── measurement     비용을 잴 때 넣은 변경
```

- 공지의 `NoticeForm`과 `NoticeView`는 요청과 응답 본문을 겸한다. 변환 단계를 줄인 대신 엔티티를 직접 내보내지는 않는다.
- 계층형도 검사한다. [`ModuleStyleTest`](../../../../../../test/java/com/example/inventory/chapter12/architecture/ModuleStyleTest.java)는 공지의 의존이 아래 계층으로만 향하는지, 두 모듈이 서로를 모르는지 확인한다. 서로 모르면 나중에 한쪽의 스타일만 바꿀 수 있다.
- [10장](../chapter10/README.md)의 전체 검사는 `domain`, `application`, `adapter` 패키지가 대상이라 공지에는 걸리지 않는다. 예외도 추가하지 않았다.
- 1장의 `layered`는 규칙이 있는데 계층형 서비스에 흩어 놓아 무너지는 예이고, 이 장의 공지는 규칙이 없어 계층형이 알맞은 예다.

## 추측해서 정한 것

확인받지 않고 정했다. 실제로 쓸 때는 업무 담당자에게 먼저 물어본다.

- **공지는 만료일 당일까지 보인다.** 날짜는 서울 시간으로 판단한다.
- **제목은 100자, 본문은 2,000자까지다.**
- **두 사람이 같은 공지를 동시에 고치면 나중 것이 남는다.** 공지는 드물게 고친다고 보았다.
- **누가 공지를 쓸 수 있는지는 검사하지 않는다.** 이 저장소에는 로그인이 없다.
- **측정에 쓴 규칙과 한도 1,000개는 지어낸 값이다.**
- **DB는 H2다.** 6장의 MySQL용 테이블 정의를 H2의 MySQL 호환 모드로 실행한다. 동시 요청처럼 DB마다 다른 동작은 6장이 실제 MySQL로 확인한다.
