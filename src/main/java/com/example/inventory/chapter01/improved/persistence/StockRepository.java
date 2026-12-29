package com.example.inventory.chapter01.improved.persistence;

import com.example.inventory.chapter01.shared.StockNotFoundException;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findByWarehouseIdAndSku(String warehouseId, String sku);

    default Stock getByWarehouseIdAndSku(String warehouseId, String sku) {
        return findByWarehouseIdAndSku(warehouseId, sku)
                .orElseThrow(() -> new StockNotFoundException(warehouseId, sku));
    }
}
