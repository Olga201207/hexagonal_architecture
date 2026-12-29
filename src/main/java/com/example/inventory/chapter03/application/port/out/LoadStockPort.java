package com.example.inventory.chapter03.application.port.out;

import com.example.inventory.chapter03.domain.Sku;
import com.example.inventory.chapter03.domain.Stock;
import com.example.inventory.chapter03.domain.WarehouseId;
import java.util.Optional;

public interface LoadStockPort {

    Optional<Stock> load(WarehouseId warehouseId, Sku sku);
}
