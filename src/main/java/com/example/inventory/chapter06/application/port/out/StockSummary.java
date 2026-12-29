package com.example.inventory.chapter06.application.port.out;

public record StockSummary(String warehouseId, String warehouseName, String sku, long onHand) {
}
