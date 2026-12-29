package com.example.inventory.chapter12;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

/** 헥사고날인 재고 이동과 계층형인 공지를 한 앱으로 띄운다. 스타일은 앱이 아니라 모듈마다 고른다. */
@SpringBootApplication
public class Chapter12Application {

    public static void main(String[] args) {
        new SpringApplicationBuilder(Chapter12Application.class).profiles("chapter12").run(args);
    }
}
