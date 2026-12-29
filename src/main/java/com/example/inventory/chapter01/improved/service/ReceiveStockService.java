package com.example.inventory.chapter01.improved.service;

import com.example.inventory.chapter01.improved.persistence.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReceiveStockService {

    private final StockRepository stockRepository;

    public ReceiveStockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Transactional
    public void receive(String warehouseId, String sku, long quantity) {
        stockRepository.getByWarehouseIdAndSku(warehouseId, sku).receive(quantity);
    }
}
