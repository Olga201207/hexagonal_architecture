package com.example.inventory.chapter03.adapter.in.web;

import com.example.inventory.chapter03.application.port.in.TransferStockCommand;
import com.example.inventory.chapter03.domain.Quantity;
import com.example.inventory.chapter03.domain.Sku;
import com.example.inventory.chapter03.domain.WarehouseId;

record TransferStockRequest(String sku, long fromWarehouseId, long toWarehouseId, long quantity) {

    TransferStockCommand toCommand() {
        return new TransferStockCommand(
                new Sku(sku),
                new WarehouseId(fromWarehouseId),
                new WarehouseId(toWarehouseId),
                new Quantity(quantity));
    }
}
