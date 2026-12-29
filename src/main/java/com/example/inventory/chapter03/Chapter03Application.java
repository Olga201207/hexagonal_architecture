package com.example.inventory.chapter03;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.PropertySource;

/** 3장 패키지만 스캔한다. 다른 장의 같은 이름 빈과 충돌하지 않도록 설정도 장별 파일에서 읽는다. */
@SpringBootApplication
@PropertySource("classpath:chapter03/chapter03.properties")
public class Chapter03Application {

    public static void main(String[] args) {
        SpringApplication.run(Chapter03Application.class, args);
    }
}
