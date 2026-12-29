package com.example.inventory.chapter08;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** 전략마다 같은 이름의 클래스가 있어, 빈 이름에 패키지까지 넣는다. */
@SpringBootApplication(nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class)
@EnableJpaRepositories(nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class)
public class Chapter08Application {

    public static void main(String[] args) {
        new SpringApplicationBuilder(Chapter08Application.class).profiles("chapter08").run(args);
    }
}
