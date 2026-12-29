package com.example.inventory.chapter08.twoway.adapter.out.persistence;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.twoway.application.port.out.LoadWarehousePort;
import com.example.inventory.chapter08.twoway.application.port.out.SaveWarehousePort;
import com.example.inventory.chapter08.twoway.domain.Warehouse;
import com.example.inventory.chapter08.shared.WarehouseNotFoundException;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class WarehousePersistenceAdapter implements LoadWarehousePort, SaveWarehousePort {

    private final WarehouseRepository repository;
    private final WarehousePersistenceMapper mapper;

    WarehousePersistenceAdapter(WarehouseRepository repository, WarehousePersistenceMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Warehouse> findById(WarehouseId id) {
        return repository.findById(id.value()).map(mapper::toDomain);
    }

    @Override
    public void save(Warehouse warehouse) {
        WarehouseJpaEntity entity = repository.findById(warehouse.id().value())
                .orElseThrow(() -> new WarehouseNotFoundException(warehouse.id()));
        mapper.copyTo(entity, warehouse);
    }
}
