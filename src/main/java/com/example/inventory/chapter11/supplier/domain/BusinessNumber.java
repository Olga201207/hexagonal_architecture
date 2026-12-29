package com.example.inventory.chapter11.supplier.domain;

import java.util.regex.Pattern;

/** 사업자등록번호. 자릿수만 검사하고 실제로 있는 번호인지는 확인하지 않는다. */
public record BusinessNumber(String value) {

    public static final String REGEXP = "[0-9]{10}";

    private static final Pattern FORMAT = Pattern.compile(REGEXP);

    public BusinessNumber {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("사업자등록번호는 숫자 10자리여야 합니다: " + value);
        }
    }
}
