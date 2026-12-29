package com.example.inventory.chapter04.domain;

import java.util.regex.Pattern;

/** 창고 코드. 대문자만 허용해 DB 콜레이션에 따라 같은 창고로 취급되는 문제를 막는다. */
public record WarehouseId(String value) implements Comparable<WarehouseId> {

    private static final Pattern FORMAT = Pattern.compile("[A-Z0-9-]{1,32}");

    public WarehouseId {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("창고 코드는 대문자, 숫자, 하이픈 1~32자여야 합니다: " + value);
        }
    }

    @Override
    public int compareTo(WarehouseId other) {
        return value.compareTo(other.value);
    }
}
