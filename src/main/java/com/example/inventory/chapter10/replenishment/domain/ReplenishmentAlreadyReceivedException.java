package com.example.inventory.chapter10.replenishment.domain;

import com.example.inventory.chapter04.domain.InventoryException;

public class ReplenishmentAlreadyReceivedException extends InventoryException {

    public ReplenishmentAlreadyReceivedException(ReplenishmentOrderId id) {
        super("이미 입고한 발주입니다: " + id.value());
    }
}
