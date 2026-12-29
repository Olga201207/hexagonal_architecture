package com.example.inventory.chapter08.full.application.port.in;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.full.domain.Warehouse;
import java.util.List;

/** 이 작업만을 위한 출력. 웹은 도메인 모델을 받지 않는다. */
public record UpdateWarehouseResult(WarehouseId id, String name, String alias, boolean closed, List<String> zones) {

    public static UpdateWarehouseResult from(Warehouse warehouse) {
        return new UpdateWarehouseResult(
                warehouse.id(),
                warehouse.profile().name(),
                warehouse.profile().alias(),
                warehouse.closed(),
                warehouse.zones());
    }
}
