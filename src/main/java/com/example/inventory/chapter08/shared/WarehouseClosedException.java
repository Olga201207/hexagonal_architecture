package com.example.inventory.chapter08.shared;

import com.example.inventory.chapter04.domain.InventoryException;
import com.example.inventory.chapter04.domain.WarehouseId;

public class WarehouseClosedException extends InventoryException {

    public WarehouseClosedException(WarehouseId id) {
        super("폐쇄된 창고의 정보는 바꿀 수 없습니다: " + id.value());
    }
}
