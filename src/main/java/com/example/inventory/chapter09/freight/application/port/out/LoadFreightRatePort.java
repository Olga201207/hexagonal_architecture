package com.example.inventory.chapter09.freight.application.port.out;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter09.freight.application.port.in.FreightRateUnavailableException;
import com.example.inventory.chapter09.freight.domain.FreightRate;

/** 환경마다 구현이 다르다. 어느 구현이 쓰이는지 유스케이스는 모른다. */
public interface LoadFreightRatePort {

    /** @throws FreightRateUnavailableException 요율을 가져오지 못했을 때 */
    FreightRate loadRate(WarehouseId from, WarehouseId to);
}
