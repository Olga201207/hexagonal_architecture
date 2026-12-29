package com.example.inventory.chapter09.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mysql.MySQLContainer;

/** 6장의 컨테이너를 함께 쓰지 않는다. 마이그레이션 목록이 달라 6장의 Flyway 검사가 실패한다. */
@TestConfiguration(proxyBeanMethods = false)
public class MySqlTestConfiguration {

    private static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    @Bean(destroyMethod = "")
    @ServiceConnection
    MySQLContainer mySqlContainer() {
        return MYSQL;
    }
}
