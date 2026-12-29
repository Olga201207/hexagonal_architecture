# 헥사고날 아키텍처 예제

『만들면서 배우는 클린 아키텍처』 1판의 개념을 장별로 다시 구현한 예제다.
책의 코드를 옮기지 않고, 창고 간 재고 이동 도메인으로 새로 작성한다.

- 기준: Java 21, Spring Boot
- Gradle 프로젝트 하나를 장마다 키우고, 장은 `com.example.inventory.chapter03`처럼 패키지로 나눈다.
- 장마다 테스트와 README를 포함한다. README는 해당 장의 패키지 디렉터리에 있다.
- 장마다 같은 이름의 클래스가 있으므로 `@SpringBootApplication`은 장별 패키지에 두고, 설정도 `application-chapter03.yml`처럼 장별 프로파일로 나눈다. 스프링 컨텍스트를 띄우는 테스트에는 `@ActiveProfiles("chapter03")`처럼 장의 프로파일을 붙인다.

## 실행

```bash
./gradlew build                 # 모든 장의 테스트
./gradlew unitTest              # Docker 없이 도는 단위 테스트만
./gradlew integrationTest       # 스프링, Docker, 실제 HTTP를 쓰는 테스트만
./gradlew bootRun -Pchapter=03  # 한 장의 애플리케이션 실행
```

6장 테스트는 MySQL 컨테이너를 띄우므로 Docker가 필요하다.
PR과 `main`에서는 GitHub Actions가 같은 빌드를 실행한다. 병합을 막는 설정은 [10장 README](src/main/java/com/example/inventory/chapter10/README.md#ci)에 있다.
스프링이나 Docker를 쓰는 테스트에는 `@Tag("integration")`을 붙인다. 이유는 [7장 README](src/main/java/com/example/inventory/chapter07/README.md)에 있다.
구조를 정한 이유는 [docs/adr](docs/adr)에 결정마다 한 파일로 남긴다. 쓰는 방법은 [11장 README](src/main/java/com/example/inventory/chapter11/README.md)에 있다.
