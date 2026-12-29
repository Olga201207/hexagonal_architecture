package com.example.inventory.domain;

public record Quantity(long value) {

    public Quantity {
        if (value < 0) {
            throw new IllegalArgumentException("수량은 음수일 수 없습니다.");
        }
    }

    public boolean isZero() {
        return value == 0;
    }
}
