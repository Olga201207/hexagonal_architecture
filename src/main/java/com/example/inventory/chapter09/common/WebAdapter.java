package com.example.inventory.chapter09.common;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.core.annotation.AliasFor;
import org.springframework.web.bind.annotation.RestController;

/**
 * HTTP 요청을 유스케이스 호출로 바꾸는 어댑터.
 * {@link RestController}를 품고 있어 요청 매핑과 {@code @WebMvcTest}가 그대로 동작한다.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@RestController
public @interface WebAdapter {

    /** 빈 이름. 비우면 클래스 이름으로 정해진다. */
    @AliasFor(annotation = RestController.class)
    String value() default "";
}
