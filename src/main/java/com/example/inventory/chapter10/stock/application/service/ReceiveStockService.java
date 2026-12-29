package com.example.inventory.chapter10.stock.application.service;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.StockNotFoundException;
import com.example.inventory.chapter10.stock.application.port.in.ReceiveStockUseCase;
import com.example.inventory.chapter10.stock.application.port.out.LoadStockPort;
import com.example.inventory.chapter10.stock.application.port.out.SaveStockPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class ReceiveStockService implements ReceiveStockUseCase {

    private final LoadStockPort loadStockPort;
    private final SaveStockPort saveStockPort;

    ReceiveStockService(LoadStockPort loadStockPort, SaveStockPort saveStockPort) {
        this.loadStockPort = loadStockPort;
        this.saveStockPort = saveStockPort;
    }

    @Override
    @Transactional
    public void receive(StockId stockId, Quantity quantity) {
        var stock = loadStockPort.findById(stockId).orElseThrow(() -> new StockNotFoundException(stockId));
        stock.receive(quantity);
        saveStockPort.save(stock);
    }
}
