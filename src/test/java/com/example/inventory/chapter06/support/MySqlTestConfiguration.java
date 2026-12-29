package com.example.inventory.chapter06.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.mysql.MySQLContainer;

@TestConfiguration(proxyBeanMethods = false)
public class MySqlTestConfiguration {

    /** 스프링 컨텍스트가 여러 개여도 컨테이너는 하나만 띄운다. JVM이 끝나면 Testcontainers가 지운다. */
    private static final MySQLContainer MYSQL = new MySQLContainer("mysql:8.4");

    @Bean(destroyMethod = "")
    @ServiceConnection
    MySQLContainer mySqlContainer() {
        return MYSQL;
    }
}
