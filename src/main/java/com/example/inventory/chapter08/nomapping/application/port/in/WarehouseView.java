package com.example.inventory.chapter08.nomapping.application.port.in;

import com.example.inventory.chapter08.nomapping.domain.Warehouse;
import java.util.List;

/** 엔티티 대신 내보내는 읽기용 값. 웹은 이 모양을 그대로 응답한다. */
public record WarehouseView(String code, String name, String alias, boolean closed, List<String> zones) {

    public static WarehouseView from(Warehouse warehouse) {
        return new WarehouseView(
                warehouse.id().value(),
                warehouse.profile().name(),
                warehouse.profile().alias(),
                warehouse.closed(),
                warehouse.zones());
    }
}
