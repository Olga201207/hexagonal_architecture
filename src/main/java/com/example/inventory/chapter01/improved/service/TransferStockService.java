package com.example.inventory.chapter01.improved.service;

import com.example.inventory.chapter01.improved.persistence.Stock;
import com.example.inventory.chapter01.improved.persistence.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 재고 이동만 맡는다. 순서만 정하고 수량 규칙은 {@link Stock}에 맡긴다. */
@Service
public class TransferStockService {

    private final StockRepository stockRepository;

    public TransferStockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Transactional
    public void transfer(String fromWarehouseId, String toWarehouseId, String sku, long quantity) {
        Stock source = stockRepository.getByWarehouseIdAndSku(fromWarehouseId, sku);
        Stock destination = stockRepository.getByWarehouseIdAndSku(toWarehouseId, sku);
        source.remove(quantity);
        destination.receive(quantity);
    }
}
