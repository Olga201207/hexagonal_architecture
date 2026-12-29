package com.example.inventory.chapter06;

import java.time.Clock;
import java.time.Duration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.Bean;

/** 4장의 유스케이스에 6장의 어댑터를 연결한다. JPA 엔티티와 리포지토리는 이 패키지에서만 찾는다. */
@SpringBootApplication(scanBasePackages = {
        "com.example.inventory.chapter04",
        "com.example.inventory.chapter06"
})
public class Chapter06Application {

    public static void main(String[] args) {
        new SpringApplicationBuilder(Chapter06Application.class).profiles("chapter06").run(args);
    }

    /**
     * DB의 DATETIME(6)에 맞춰 마이크로초까지만 센다.
     * 나노초를 그대로 쓰면 첫 응답의 시각과, 저장했다가 다시 읽은 재시도 응답의 시각이 달라진다.
     */
    @Bean
    Clock clock() {
        return Clock.tick(Clock.systemUTC(), Duration.ofNanos(1_000));
    }
}
