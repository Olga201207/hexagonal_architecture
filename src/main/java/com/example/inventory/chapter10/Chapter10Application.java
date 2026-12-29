package com.example.inventory.chapter10;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

/** 재고와 보충 발주를 연결한다. 두 기능은 서로의 구현을 모르고, 스프링이 포트와 이벤트로 이어 준다. */
@SpringBootApplication
public class Chapter10Application {

    public static void main(String[] args) {
        new SpringApplicationBuilder(Chapter10Application.class).profiles("chapter10").run(args);
    }
}
