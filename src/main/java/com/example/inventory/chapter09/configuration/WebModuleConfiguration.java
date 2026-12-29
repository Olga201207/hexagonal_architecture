package com.example.inventory.chapter09.configuration;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/** 5장의 컨트롤러와 예외 변환. 5장의 실행 클래스까지 스캔하지 않도록 웹 어댑터 패키지만 지정한다. */
@Configuration(proxyBeanMethods = false)
@ComponentScan("com.example.inventory.chapter05.adapter.in.web")
public class WebModuleConfiguration {
}
