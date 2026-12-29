package com.example.inventory.chapter04.domain;

import java.util.regex.Pattern;

/** 재고를 세는 품목 단위. */
public record Sku(String value) implements Comparable<Sku> {

    private static final Pattern FORMAT = Pattern.compile("[A-Z0-9-]{1,32}");

    public Sku {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("SKU는 대문자, 숫자, 하이픈 1~32자여야 합니다: " + value);
        }
    }

    @Override
    public int compareTo(Sku other) {
        return value.compareTo(other.value);
    }
}
