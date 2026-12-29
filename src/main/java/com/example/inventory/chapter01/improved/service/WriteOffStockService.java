package com.example.inventory.chapter01.improved.service;

import com.example.inventory.chapter01.improved.persistence.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WriteOffStockService {

    private final StockRepository stockRepository;

    public WriteOffStockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Transactional
    public void writeOff(String warehouseId, String sku, long quantity) {
        stockRepository.getByWarehouseIdAndSku(warehouseId, sku).remove(quantity);
    }
}
