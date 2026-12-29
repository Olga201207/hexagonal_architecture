package com.example.inventory.chapter08.oneway.application.service;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.oneway.application.port.in.UpdateWarehouseUseCase;
import com.example.inventory.chapter08.oneway.application.port.out.LoadWarehousePort;
import com.example.inventory.chapter08.oneway.application.port.out.SaveWarehousePort;
import com.example.inventory.chapter08.oneway.domain.Warehouse;
import com.example.inventory.chapter08.oneway.domain.WarehouseProfile;
import com.example.inventory.chapter08.oneway.domain.WarehouseState;
import com.example.inventory.chapter08.shared.WarehouseNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class UpdateWarehouseService implements UpdateWarehouseUseCase {

    private final LoadWarehousePort loadWarehousePort;
    private final SaveWarehousePort saveWarehousePort;

    UpdateWarehouseService(LoadWarehousePort loadWarehousePort, SaveWarehousePort saveWarehousePort) {
        this.loadWarehousePort = loadWarehousePort;
        this.saveWarehousePort = saveWarehousePort;
    }

    @Override
    @Transactional
    public WarehouseState update(WarehouseId id, WarehouseProfile profile) {
        Warehouse warehouse = loadWarehousePort.findById(id)
                .map(Warehouse::from)
                .orElseThrow(() -> new WarehouseNotFoundException(id));
        warehouse.changeProfile(profile);
        saveWarehousePort.save(warehouse);
        return warehouse;
    }
}
