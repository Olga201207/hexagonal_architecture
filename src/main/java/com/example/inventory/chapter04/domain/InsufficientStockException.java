package com.example.inventory.chapter04.domain;

public class InsufficientStockException extends InventoryException {

    private final StockId stockId;
    private final Quantity requested;
    private final Quantity onHand;

    public InsufficientStockException(StockId stockId, Quantity requested, Quantity onHand) {
        super("재고가 부족합니다: 창고=%s, SKU=%s, 요청=%d, 보유=%d".formatted(
                stockId.warehouseId().value(), stockId.sku().value(), requested.value(), onHand.value()));
        this.stockId = stockId;
        this.requested = requested;
        this.onHand = onHand;
    }

    public StockId stockId() {
        return stockId;
    }

    public Quantity requested() {
        return requested;
    }

    public Quantity onHand() {
        return onHand;
    }
}
