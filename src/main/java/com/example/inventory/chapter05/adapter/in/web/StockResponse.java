package com.example.inventory.chapter05.adapter.in.web;

import com.example.inventory.chapter04.application.port.in.StockLevel;

record StockResponse(String warehouseId, String sku, long onHand) {

    static StockResponse from(StockLevel level) {
        return new StockResponse(
                level.stockId().warehouseId().value(),
                level.stockId().sku().value(),
                level.onHand().value());
    }
}
