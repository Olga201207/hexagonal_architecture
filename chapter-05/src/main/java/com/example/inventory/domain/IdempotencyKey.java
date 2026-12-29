package com.example.inventory.domain;

import java.util.regex.Pattern;

public record IdempotencyKey(String value) {

    private static final Pattern FORMAT = Pattern.compile("[!-~]{1,64}");

    public IdempotencyKey {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("멱등키 형식이 올바르지 않습니다.");
        }
    }
}
