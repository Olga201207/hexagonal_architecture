package com.example.inventory.chapter08.twoway.adapter.in.web;

import com.example.inventory.chapter08.twoway.domain.Warehouse;
import java.util.List;

record WarehouseResponse(String code, String name, boolean closed, List<String> zones) {

    static WarehouseResponse from(Warehouse warehouse) {
        return new WarehouseResponse(
                warehouse.id().value(),
                warehouse.profile().name(),
                warehouse.closed(),
                warehouse.zones());
    }
}
