package com.example.inventory.chapter08.oneway.application.port.out;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.oneway.domain.WarehouseState;
import java.util.Optional;

public interface LoadWarehousePort {

    Optional<WarehouseState> findById(WarehouseId id);
}
