package com.example.inventory.domain;

public class InsufficientStockException extends InventoryException {

    private final Quantity requested;
    private final Quantity available;

    public InsufficientStockException(Quantity requested, Quantity available) {
        super("재고가 부족합니다. 요청 %d, 가능 %d".formatted(requested.value(), available.value()));
        this.requested = requested;
        this.available = available;
    }

    public Quantity requested() {
        return requested;
    }

    public Quantity available() {
        return available;
    }
}
