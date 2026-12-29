package com.example.inventory.chapter09;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

/**
 * 4장의 유스케이스, 5장의 API, 6장의 DB 코드를 하나의 앱으로 띄운다.
 * 스캔 범위는 9장 패키지뿐이고, 앞 장의 코드는 configuration 패키지의 모듈 설정이 고른 것만 들어온다.
 */
@SpringBootApplication
public class Chapter09Application {

    public static void main(String[] args) {
        new SpringApplicationBuilder(Chapter09Application.class).profiles("chapter09").run(args);
    }
}
