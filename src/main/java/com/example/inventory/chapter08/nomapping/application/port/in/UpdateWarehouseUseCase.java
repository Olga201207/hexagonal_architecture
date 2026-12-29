package com.example.inventory.chapter08.nomapping.application.port.in;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.nomapping.domain.WarehouseProfile;

public interface UpdateWarehouseUseCase {

    WarehouseView update(WarehouseId id, WarehouseProfile profile);
}
