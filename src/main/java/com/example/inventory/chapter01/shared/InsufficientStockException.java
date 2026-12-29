package com.example.inventory.chapter01.shared;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String warehouseId, String sku, long requested, long onHand) {
        super("재고가 부족합니다: 창고=%s, SKU=%s, 요청=%d, 보유=%d".formatted(warehouseId, sku, requested, onHand));
    }
}
