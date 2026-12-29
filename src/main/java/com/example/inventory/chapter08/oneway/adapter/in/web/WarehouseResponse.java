package com.example.inventory.chapter08.oneway.adapter.in.web;

import com.example.inventory.chapter08.oneway.domain.WarehouseState;
import java.util.List;

record WarehouseResponse(String code, String name, String alias, boolean closed, List<String> zones) {

    static WarehouseResponse from(WarehouseState state) {
        return new WarehouseResponse(
                state.id().value(),
                state.name(),
                state.alias(),
                state.closed(),
                state.zones());
    }
}
