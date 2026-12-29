package com.example.inventory.chapter11.supplier.domain;

import com.example.inventory.chapter04.domain.InventoryException;

public class SupplierNotFoundException extends InventoryException {

    public SupplierNotFoundException(SupplierCode code) {
        super("등록되지 않은 공급사입니다: " + code.value());
    }
}
