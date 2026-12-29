package com.example.inventory.chapter09.freight.domain;

import com.example.inventory.chapter04.domain.Quantity;

/** 한 구간에서 한 개를 옮기는 운임(원). */
public record FreightRate(long wonPerUnit) {

    public FreightRate {
        if (wonPerUnit <= 0) {
            throw new IllegalArgumentException("개당 운임은 1원 이상이어야 합니다: " + wonPerUnit);
        }
    }

    public long costOf(Quantity quantity) {
        return Math.multiplyExact(wonPerUnit, quantity.value());
    }
}
