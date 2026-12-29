package com.example.inventory.chapter08.nomapping.application.service;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.nomapping.application.port.in.UpdateWarehouseUseCase;
import com.example.inventory.chapter08.nomapping.application.port.in.WarehouseView;
import com.example.inventory.chapter08.nomapping.application.port.out.LoadWarehousePort;
import com.example.inventory.chapter08.nomapping.domain.Warehouse;
import com.example.inventory.chapter08.nomapping.domain.WarehouseProfile;
import com.example.inventory.chapter08.shared.WarehouseNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class UpdateWarehouseService implements UpdateWarehouseUseCase {

    private final LoadWarehousePort loadWarehousePort;

    UpdateWarehouseService(LoadWarehousePort loadWarehousePort) {
        this.loadWarehousePort = loadWarehousePort;
    }

    @Override
    @Transactional
    public WarehouseView update(WarehouseId id, WarehouseProfile profile) {
        Warehouse warehouse = loadWarehousePort.findById(id.value())
                .orElseThrow(() -> new WarehouseNotFoundException(id));
        // 저장 호출이 없다. 엔티티라서 변경 감지가 UPDATE를 보낸다.
        warehouse.changeProfile(profile);
        // 구역은 지연 로딩이므로 트랜잭션이 끝나기 전에 옮겨 담는다.
        return WarehouseView.from(warehouse);
    }
}
