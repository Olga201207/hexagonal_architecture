package com.example.inventory.chapter08.full.application.port.out;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.full.domain.Warehouse;
import java.util.Optional;

public interface LoadWarehousePort {

    Optional<Warehouse> findById(WarehouseId id);
}
