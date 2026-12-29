package com.example.inventory.chapter04.domain;

import java.util.regex.Pattern;

/** 재시도를 알아보기 위해 호출자가 요청마다 만드는 키. 대소문자를 구분한다. */
public record IdempotencyKey(String value) {

    private static final Pattern FORMAT = Pattern.compile("[\\x21-\\x7E]{1,64}");

    public IdempotencyKey {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("멱등키는 공백 없는 ASCII 1~64자여야 합니다");
        }
    }
}
