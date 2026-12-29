package com.example.inventory.chapter05;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

/** 5장 패키지만 스캔한다. 유스케이스 구현체를 스캔하지 않으므로 웹 테스트의 기준 설정으로만 쓴다. */
@SpringBootApplication
public class Chapter05Application {

    public static void main(String[] args) {
        new SpringApplicationBuilder(Chapter05Application.class).profiles("chapter05").run(args);
    }
}
