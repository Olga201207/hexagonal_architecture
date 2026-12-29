package com.example.inventory.application.port.out;

import com.example.inventory.domain.Sku;
import com.example.inventory.domain.Stock;
import com.example.inventory.domain.WarehouseId;
import java.util.Optional;

public interface LoadStockPort {

    Optional<Stock> load(WarehouseId warehouseId, Sku sku);
}
