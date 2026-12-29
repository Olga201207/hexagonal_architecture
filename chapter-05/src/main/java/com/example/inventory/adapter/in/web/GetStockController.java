package com.example.inventory.adapter.in.web;

import com.example.inventory.application.port.in.GetStockQuery;
import com.example.inventory.domain.Quantity;
import com.example.inventory.domain.Sku;
import com.example.inventory.domain.WarehouseId;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class GetStockController {

    private final GetStockQuery getStockQuery;

    GetStockController(GetStockQuery getStockQuery) {
        this.getStockQuery = getStockQuery;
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
        Quantity quantity = getStockQuery.getQuantity(new WarehouseId(warehouseId), new Sku(sku));
        return new StockResponse(warehouseId, sku, quantity.value());
    }
}
