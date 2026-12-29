package com.example.inventory.chapter04.domain;

public class StockNotFoundException extends InventoryException {

    private final StockId stockId;

    public StockNotFoundException(StockId stockId) {
        super("창고가 취급하지 않는 SKU입니다: 창고=%s, SKU=%s".formatted(
                stockId.warehouseId().value(), stockId.sku().value()));
        this.stockId = stockId;
    }

    public StockId stockId() {
        return stockId;
    }
}
