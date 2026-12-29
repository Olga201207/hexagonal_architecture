package com.example.inventory.chapter01.improved.web;

import com.example.inventory.chapter01.improved.service.GetStockService;
import com.example.inventory.chapter01.shared.StockLevel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class GetStockController {

    private final GetStockService getStockService;

    GetStockController(GetStockService getStockService) {
        this.getStockService = getStockService;
    }

    @GetMapping("/improved/stocks/{warehouseId}/{sku}")
    StockLevel get(@PathVariable String warehouseId, @PathVariable String sku) {
        return getStockService.get(warehouseId, sku);
    }
}
