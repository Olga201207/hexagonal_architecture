package com.example.inventory.chapter08.full.adapter.in.web;

import com.example.inventory.chapter08.full.application.port.in.UpdateWarehouseResult;
import java.util.List;

record UpdateWarehouseResponse(String code, String name, String alias, boolean closed, List<String> zones) {

    static UpdateWarehouseResponse from(UpdateWarehouseResult result) {
        return new UpdateWarehouseResponse(
                result.id().value(),
                result.name(),
                result.alias(),
                result.closed(),
                result.zones());
    }
}
