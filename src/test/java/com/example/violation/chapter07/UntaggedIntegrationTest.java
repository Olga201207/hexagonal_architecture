package com.example.violation.chapter07;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;

/** 태그를 일부러 빠뜨렸다. abstract라서 JUnit이 실행하지는 않는다. */
@ActiveProfiles("chapter07")
public abstract class UntaggedIntegrationTest {

    @Test
    void test() {
    }
}
