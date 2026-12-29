package com.example.inventory.chapter04.domain;

/** 0 이상의 수량. 음수 수량은 만들 수 없으므로 음수 재고도 만들 수 없다. */
public record Quantity(long value) implements Comparable<Quantity> {

    public static final Quantity ZERO = new Quantity(0);

    public Quantity {
        if (value < 0) {
            throw new IllegalArgumentException("수량은 0 이상이어야 합니다: " + value);
        }
    }

    public Quantity plus(Quantity other) {
        return new Quantity(Math.addExact(value, other.value));
    }

    public Quantity minus(Quantity other) {
        return new Quantity(value - other.value);
    }

    public boolean isLessThan(Quantity other) {
        return compareTo(other) < 0;
    }

    public boolean isZero() {
        return value == 0;
    }

    @Override
    public int compareTo(Quantity other) {
        return Long.compare(value, other.value);
    }
}
