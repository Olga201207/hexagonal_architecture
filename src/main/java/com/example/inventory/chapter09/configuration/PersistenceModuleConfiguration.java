package com.example.inventory.chapter09.configuration;

import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * DB를 쓰는 어댑터 전부. 이 설정만 불러오면 웹과 유스케이스 없이 영속성만 띄울 수 있다.
 *
 * <p>스프링 부트는 실행 클래스의 패키지에서만 엔티티와 리포지토리를 찾는다.
 * 6장의 것은 그 밖에 있으므로 두 어노테이션으로 위치를 알려 준다. 한 패키지로 된 앱이라면 필요 없다.
 */
@Configuration(proxyBeanMethods = false)
@ComponentScan({
        PersistenceModuleConfiguration.CHAPTER06_PERSISTENCE,
        "com.example.inventory.chapter09.freight.adapter.out.persistence"
})
@EntityScan(PersistenceModuleConfiguration.CHAPTER06_PERSISTENCE)
@EnableJpaRepositories(PersistenceModuleConfiguration.CHAPTER06_PERSISTENCE)
public class PersistenceModuleConfiguration {

    static final String CHAPTER06_PERSISTENCE = "com.example.inventory.chapter06.adapter.out.persistence";
}
