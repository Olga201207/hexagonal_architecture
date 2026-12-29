package com.example.inventory.chapter11.supplier.domain;

import java.util.regex.Pattern;

/** 우리 회사가 공급사에 붙이는 코드. */
public record SupplierCode(String value) {

    public static final String REGEXP = "[A-Z0-9-]{1,32}";

    private static final Pattern FORMAT = Pattern.compile(REGEXP);

    public SupplierCode {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("공급사 코드는 대문자, 숫자, 하이픈 1~32자여야 합니다: " + value);
        }
    }
}
