package com.example.inventory.chapter12.configuration;

import java.time.Clock;
import java.time.Duration;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** 헥사고날 모듈. 4장의 유스케이스, 5장의 웹 어댑터, 6장의 영속성 어댑터를 고치지 않고 가져온다. */
@Configuration(proxyBeanMethods = false)
@ComponentScan({
        "com.example.inventory.chapter04.application.service",
        "com.example.inventory.chapter05.adapter.in.web",
        StockTransferModuleConfiguration.PERSISTENCE
})
@EntityScan(StockTransferModuleConfiguration.PERSISTENCE)
@EnableJpaRepositories(StockTransferModuleConfiguration.PERSISTENCE)
class StockTransferModuleConfiguration {

    static final String PERSISTENCE = "com.example.inventory.chapter06.adapter.out.persistence";

    /** 6장의 DATETIME(6)에 맞춰 마이크로초까지만 센다. 공지도 같은 시계를 쓴다. */
    @Bean
    Clock clock() {
        return Clock.tick(Clock.systemUTC(), Duration.ofNanos(1_000));
    }
}
