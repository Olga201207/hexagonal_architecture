package com.example.inventory.chapter08.twoway.adapter.out.persistence;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.twoway.domain.Warehouse;
import com.example.inventory.chapter08.twoway.domain.WarehouseProfile;
import org.springframework.stereotype.Component;

@Component
class WarehousePersistenceMapper {

    Warehouse toDomain(WarehouseJpaEntity entity) {
        return new Warehouse(
                new WarehouseId(entity.getId()),
                new WarehouseProfile(entity.getName(), entity.getAlias()),
                entity.isClosed(),
                entity.getZones());
    }

    /** 관리 중인 엔티티의 값만 바꾼다. UPDATE는 변경 감지가 보낸다. */
    void copyTo(WarehouseJpaEntity entity, Warehouse warehouse) {
        entity.changeProfile(warehouse.profile().name(), warehouse.profile().alias());
    }
}
