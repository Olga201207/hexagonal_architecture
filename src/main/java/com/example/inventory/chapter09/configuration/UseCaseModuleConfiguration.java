package com.example.inventory.chapter09.configuration;

import java.time.Clock;
import java.time.Duration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/** 4장의 서비스. package-private이라 여기서 new로 만들 수 없으므로 패키지를 지정해 스캔한다. */
@Configuration(proxyBeanMethods = false)
@ComponentScan("com.example.inventory.chapter04.application.service")
public class UseCaseModuleConfiguration {

    /** 직접 고칠 수 없는 JDK 객체라 {@code @Bean}으로 등록한다. DATETIME(6)에 맞춰 마이크로초까지만 센다. */
    @Bean
    Clock clock() {
        return Clock.tick(Clock.systemUTC(), Duration.ofNanos(1_000));
    }
}
