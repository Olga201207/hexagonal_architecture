package com.example.inventory.chapter09.common;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Component;

/** 인커밍 포트를 구현하는 서비스. 안에 {@link Component}가 있어 스캔 대상이 된다. */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface UseCase {

    /** 빈 이름. 비우면 클래스 이름으로 정해진다. */
    @AliasFor(annotation = Component.class)
    String value() default "";
}
