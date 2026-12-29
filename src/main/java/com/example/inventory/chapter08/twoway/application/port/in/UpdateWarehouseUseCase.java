package com.example.inventory.chapter08.twoway.application.port.in;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.twoway.domain.Warehouse;
import com.example.inventory.chapter08.twoway.domain.WarehouseProfile;

public interface UpdateWarehouseUseCase {

    Warehouse update(WarehouseId id, WarehouseProfile profile);
}
