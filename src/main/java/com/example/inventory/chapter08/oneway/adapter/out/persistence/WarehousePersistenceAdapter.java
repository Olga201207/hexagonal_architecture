package com.example.inventory.chapter08.oneway.adapter.out.persistence;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.oneway.application.port.out.LoadWarehousePort;
import com.example.inventory.chapter08.oneway.application.port.out.SaveWarehousePort;
import com.example.inventory.chapter08.oneway.domain.WarehouseState;
import com.example.inventory.chapter08.shared.WarehouseNotFoundException;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class WarehousePersistenceAdapter implements LoadWarehousePort, SaveWarehousePort {

    private final WarehouseRepository repository;

    WarehousePersistenceAdapter(WarehouseRepository repository) {
        this.repository = repository;
    }

    /** 엔티티를 그대로 내보낸다. 받는 쪽은 인터페이스만 보고 엔티티인지 알 수 없다. */
    @Override
    public Optional<WarehouseState> findById(WarehouseId id) {
        return repository.findById(id.value()).map(WarehouseState.class::cast);
    }

    @Override
    public void save(WarehouseState warehouse) {
        WarehouseJpaEntity entity = repository.findById(warehouse.id().value())
                .orElseThrow(() -> new WarehouseNotFoundException(warehouse.id()));
        entity.changeProfile(warehouse.name(), warehouse.alias());
    }
}
