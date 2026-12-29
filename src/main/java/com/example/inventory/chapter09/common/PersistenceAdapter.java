package com.example.inventory.chapter09.common;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Component;

/** 아웃고잉 포트를 DB로 구현하는 어댑터. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface PersistenceAdapter {

    /** 빈 이름. 비우면 클래스 이름으로 정해진다. */
    @AliasFor(annotation = Component.class)
    String value() default "";
}
