package com.example.inventory.chapter10.replenishment.domain;

import com.example.inventory.chapter04.domain.InventoryException;

public class ReplenishmentNotFoundException extends InventoryException {

    public ReplenishmentNotFoundException(ReplenishmentOrderId id) {
        super("발주를 찾을 수 없습니다: " + id.value());
    }
}
