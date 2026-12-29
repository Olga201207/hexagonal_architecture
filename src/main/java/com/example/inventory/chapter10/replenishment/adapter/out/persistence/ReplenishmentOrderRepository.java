package com.example.inventory.chapter10.replenishment.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface ReplenishmentOrderRepository extends JpaRepository<ReplenishmentOrderJpaEntity, UUID> {

    Optional<ReplenishmentOrderJpaEntity> findByWarehouseIdAndSkuAndReceivedFalse(String warehouseId, String sku);
}
