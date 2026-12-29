package com.example.inventory.domain;

import java.util.regex.Pattern;

public record Sku(String value) {

    private static final Pattern FORMAT = Pattern.compile("[A-Z0-9-]{1,32}");

    public Sku {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("SKU 형식이 올바르지 않습니다.");
        }
    }
}
