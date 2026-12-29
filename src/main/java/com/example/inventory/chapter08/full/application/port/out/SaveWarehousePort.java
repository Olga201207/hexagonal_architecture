package com.example.inventory.chapter08.full.application.port.out;

import com.example.inventory.chapter08.full.domain.Warehouse;

public interface SaveWarehousePort {

    /** 이미 등록된 창고의 바뀐 상태를 저장한다. */
    void save(Warehouse warehouse);
}
