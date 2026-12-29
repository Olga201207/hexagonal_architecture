package com.example.inventory.chapter11.supplier.domain;

import com.example.inventory.chapter04.domain.InventoryException;

public class DuplicateSupplierException extends InventoryException {

    public DuplicateSupplierException(SupplierCode code) {
        super("이미 등록된 공급사 코드입니다: " + code.value());
    }
}
