package com.example.inventory.chapter11.adjustmentreason.withservice.domain;

import com.example.inventory.chapter04.domain.InventoryException;

public class AdjustmentReasonInUseException extends InventoryException {

    public AdjustmentReasonInUseException(String code) {
        super("재고 실사가 쓰는 사유는 지울 수 없습니다: " + code);
    }
}
