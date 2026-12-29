package com.example.inventory.chapter10.stock.adapter.out.persistence;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

interface StockRepository extends JpaRepository<StockJpaEntity, Long> {

    Optional<StockJpaEntity> findByWarehouseIdAndSku(String warehouseId, String sku);
}
