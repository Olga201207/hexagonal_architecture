package com.example.inventory.domain;

import java.util.regex.Pattern;

public record WarehouseId(String value) {

    private static final Pattern FORMAT = Pattern.compile("[A-Z0-9-]{1,32}");

    public WarehouseId {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw new IllegalArgumentException("창고 ID 형식이 올바르지 않습니다.");
        }
    }
}
