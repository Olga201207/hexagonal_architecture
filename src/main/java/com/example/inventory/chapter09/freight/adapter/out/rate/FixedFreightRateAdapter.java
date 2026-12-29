package com.example.inventory.chapter09.freight.adapter.out.rate;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter09.freight.application.port.out.LoadFreightRatePort;
import com.example.inventory.chapter09.freight.domain.FreightRate;

/** 외부 API 없이 개발할 때 쓰는 가짜 구현. 모든 구간에 같은 요율을 돌려준다. */
public class FixedFreightRateAdapter implements LoadFreightRatePort {

    private final FreightRate rate;

    public FixedFreightRateAdapter(FreightRate rate) {
        this.rate = rate;
    }

    @Override
    public FreightRate loadRate(WarehouseId from, WarehouseId to) {
        return rate;
    }
}
