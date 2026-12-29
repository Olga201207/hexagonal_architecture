package com.example.inventory.adapter.out.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataStockRepository extends JpaRepository<StockJpaEntity, Long> {

    Optional<StockJpaEntity> findByWarehouseIdAndSku(long warehouseId, String sku);
}
