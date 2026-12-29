package com.example.inventory.chapter11;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/** noservice와 withservice에 같은 이름의 클래스가 있어, 빈 이름에 패키지까지 넣는다. */
@SpringBootApplication(nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class)
@EnableJpaRepositories(nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class)
public class Chapter11Application {

    public static void main(String[] args) {
        new SpringApplicationBuilder(Chapter11Application.class).profiles("chapter11").run(args);
    }
}
