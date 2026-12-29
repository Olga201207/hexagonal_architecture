package com.example.inventory.chapter08.oneway.application.port.out;

import com.example.inventory.chapter08.oneway.domain.WarehouseState;

public interface SaveWarehousePort {

    /** 이미 등록된 창고의 바뀐 상태를 저장한다. */
    void save(WarehouseState warehouse);
}
