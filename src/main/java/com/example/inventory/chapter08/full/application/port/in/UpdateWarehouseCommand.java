package com.example.inventory.chapter08.full.application.port.in;

import com.example.inventory.chapter04.domain.WarehouseId;

/** 이 작업만을 위한 입력. 다른 작업과 나눠 쓰지 않는다. */
public record UpdateWarehouseCommand(WarehouseId id, String name, String alias) {
}
