package com.example.inventory.chapter03.domain;

public record Quantity(long value) {

    public static final Quantity ZERO = new Quantity(0);

    public Quantity {
        if (value < 0) {
            throw new IllegalArgumentException("수량은 음수일 수 없습니다: " + value);
        }
    }

    public Quantity plus(Quantity other) {
        return new Quantity(Math.addExact(value, other.value));
    }

    public Quantity minus(Quantity other) {
        return new Quantity(value - other.value);
    }

    public boolean isLessThan(Quantity other) {
        return value < other.value;
    }

    public boolean isZero() {
        return value == 0;
    }
}
