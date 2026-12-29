package com.example.inventory.chapter03.domain;

public record WarehouseId(long value) {

    public WarehouseId {
        if (value <= 0) {
            throw new IllegalArgumentException("창고 ID는 양수여야 합니다: " + value);
        }
    }
}
