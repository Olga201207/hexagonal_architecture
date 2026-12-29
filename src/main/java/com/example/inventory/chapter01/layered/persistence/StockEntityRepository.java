package com.example.inventory.chapter01.layered.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockEntityRepository extends JpaRepository<StockEntity, Long> {

    Optional<StockEntity> findByWarehouseIdAndSku(String warehouseId, String sku);
}
