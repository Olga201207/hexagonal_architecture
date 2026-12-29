package com.example.inventory.adapter.in.web;

import com.example.inventory.application.port.in.StockLevel;

record StockResponse(String warehouseId, String sku, long onHand) {

    static StockResponse from(StockLevel level) {
        return new StockResponse(
                level.stockId().warehouseId().value(),
                level.stockId().sku().value(),
                level.onHand().value());
    }
}
