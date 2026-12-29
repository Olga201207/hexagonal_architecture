package com.example.inventory.chapter08.shared;

import com.example.inventory.chapter04.domain.InventoryException;
import com.example.inventory.chapter04.domain.WarehouseId;

public class WarehouseNotFoundException extends InventoryException {

    public WarehouseNotFoundException(WarehouseId id) {
        super("등록되지 않은 창고입니다: " + id.value());
    }
}
