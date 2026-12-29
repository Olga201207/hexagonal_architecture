package com.example.inventory.chapter08.full.application.service;

import com.example.inventory.chapter08.full.application.port.in.UpdateWarehouseCommand;
import com.example.inventory.chapter08.full.application.port.in.UpdateWarehouseResult;
import com.example.inventory.chapter08.full.application.port.in.UpdateWarehouseUseCase;
import com.example.inventory.chapter08.full.application.port.out.LoadWarehousePort;
import com.example.inventory.chapter08.full.application.port.out.SaveWarehousePort;
import com.example.inventory.chapter08.full.domain.Warehouse;
import com.example.inventory.chapter08.full.domain.WarehouseProfile;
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
    public UpdateWarehouseResult update(UpdateWarehouseCommand command) {
        Warehouse warehouse = loadWarehousePort.findById(command.id())
                .orElseThrow(() -> new WarehouseNotFoundException(command.id()));
        warehouse.changeProfile(new WarehouseProfile(command.name(), command.alias()));
        saveWarehousePort.save(warehouse);
        return UpdateWarehouseResult.from(warehouse);
    }
}
