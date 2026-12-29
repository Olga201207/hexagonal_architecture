package com.example.inventory.chapter08.oneway.application.port.in;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.oneway.domain.WarehouseProfile;
import com.example.inventory.chapter08.oneway.domain.WarehouseState;

public interface UpdateWarehouseUseCase {

    WarehouseState update(WarehouseId id, WarehouseProfile profile);
}
