package com.example.inventory.chapter01.shared;

public class StockNotFoundException extends RuntimeException {

    public StockNotFoundException(String warehouseId, String sku) {
        super("재고가 없습니다: 창고=%s, SKU=%s".formatted(warehouseId, sku));
    }
}
