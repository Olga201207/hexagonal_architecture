package com.example.inventory.chapter04.application.service;

import com.example.inventory.chapter04.application.port.in.GetStockLevelQuery;
import com.example.inventory.chapter04.application.port.in.StockLevel;
import com.example.inventory.chapter04.application.port.out.LoadStockPort;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.StockNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class GetStockLevelService implements GetStockLevelQuery {

    private final LoadStockPort loadStockPort;

    GetStockLevelService(LoadStockPort loadStockPort) {
        this.loadStockPort = loadStockPort;
    }

    @Override
    @Transactional(readOnly = true)
    public StockLevel getStockLevel(StockId stockId) {
        return loadStockPort.findById(stockId)
                .map(stock -> new StockLevel(stock.id(), stock.onHand()))
                .orElseThrow(() -> new StockNotFoundException(stockId));
    }
}
