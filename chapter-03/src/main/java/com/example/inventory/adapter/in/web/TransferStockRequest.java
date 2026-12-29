package com.example.inventory.adapter.in.web;

import com.example.inventory.application.port.in.TransferStockCommand;
import com.example.inventory.domain.Quantity;
import com.example.inventory.domain.Sku;
import com.example.inventory.domain.WarehouseId;

record TransferStockRequest(String sku, long fromWarehouseId, long toWarehouseId, long quantity) {

    TransferStockCommand toCommand() {
        return new TransferStockCommand(
                new Sku(sku),
                new WarehouseId(fromWarehouseId),
                new WarehouseId(toWarehouseId),
                new Quantity(quantity));
    }
}
