package com.example.inventory.chapter12.configuration;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** 계층형 모듈. 재고 이동 모듈이 엔티티와 리포지토리 위치를 직접 지정해 자동 탐색이 꺼지므로 여기서도 지정한다. */
@Configuration(proxyBeanMethods = false)
@EntityScan(NoticeModuleConfiguration.PERSISTENCE)
@EnableJpaRepositories(NoticeModuleConfiguration.PERSISTENCE)
class NoticeModuleConfiguration {

    static final String PERSISTENCE = "com.example.inventory.chapter12.notice.persistence";
}
