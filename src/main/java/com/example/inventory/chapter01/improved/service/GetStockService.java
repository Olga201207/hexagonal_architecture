package com.example.inventory.chapter01.improved.service;

import com.example.inventory.chapter01.improved.persistence.Stock;
import com.example.inventory.chapter01.improved.persistence.StockRepository;
import com.example.inventory.chapter01.shared.StockLevel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GetStockService {

    private final StockRepository stockRepository;

    public GetStockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Transactional(readOnly = true)
    public StockLevel get(String warehouseId, String sku) {
        Stock stock = stockRepository.getByWarehouseIdAndSku(warehouseId, sku);
        return new StockLevel(warehouseId, sku, stock.getOnHand(), stock.isSoldOut());
    }
}
