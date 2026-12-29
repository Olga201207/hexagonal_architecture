package com.example.inventory.chapter08.twoway.application.port.out;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.twoway.domain.Warehouse;
import java.util.Optional;

public interface LoadWarehousePort {

    Optional<Warehouse> findById(WarehouseId id);
}
