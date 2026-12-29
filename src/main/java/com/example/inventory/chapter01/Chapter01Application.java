package com.example.inventory.chapter01;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

/** 무너진 계층형(layered)과 개선판(improved)을 함께 띄운다. 같은 요청을 보내 결과를 비교할 수 있다. */
@SpringBootApplication
public class Chapter01Application {

    public static void main(String[] args) {
        new SpringApplicationBuilder(Chapter01Application.class).profiles("chapter01").run(args);
    }
}
