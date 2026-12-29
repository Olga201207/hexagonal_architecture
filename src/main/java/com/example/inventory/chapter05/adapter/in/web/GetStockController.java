package com.example.inventory.chapter05.adapter.in.web;

import com.example.inventory.chapter04.application.port.in.GetStockLevelQuery;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.WarehouseId;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class GetStockController {

    private final GetStockLevelQuery getStockLevelQuery;

    GetStockController(GetStockLevelQuery getStockLevelQuery) {
        this.getStockLevelQuery = getStockLevelQuery;
    }

    @GetMapping("/warehouses/{warehouseId}/stocks/{sku}")
    StockResponse getStock(
            @PathVariable("warehouseId")
            @Pattern(regexp = InputFormat.CODE, message = InputFormat.CODE_MESSAGE)
            String warehouseId,
            @PathVariable("sku")
            @Pattern(regexp = InputFormat.CODE, message = InputFormat.CODE_MESSAGE)
            String sku
    ) {
        StockId stockId = new StockId(new WarehouseId(warehouseId), new Sku(sku));
        return StockResponse.from(getStockLevelQuery.getStockLevel(stockId));
    }
}
