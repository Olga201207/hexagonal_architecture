package com.example.inventory.chapter01.shared;

/** 재고 조회 응답. */
public record StockLevel(String warehouseId, String sku, long onHand, boolean soldOut) {
}
