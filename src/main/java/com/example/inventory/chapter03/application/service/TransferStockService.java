package com.example.inventory.chapter03.application.service;

import com.example.inventory.chapter03.application.port.in.StockNotFoundException;
import com.example.inventory.chapter03.application.port.in.TransferStockCommand;
import com.example.inventory.chapter03.application.port.in.TransferStockUseCase;
import com.example.inventory.chapter03.application.port.out.LoadStockPort;
import com.example.inventory.chapter03.application.port.out.SaveStockPort;
import com.example.inventory.chapter03.domain.Stock;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class TransferStockService implements TransferStockUseCase {

    private final LoadStockPort loadStockPort;
    private final SaveStockPort saveStockPort;

    TransferStockService(LoadStockPort loadStockPort, SaveStockPort saveStockPort) {
        this.loadStockPort = loadStockPort;
        this.saveStockPort = saveStockPort;
    }

    @Override
    @Transactional
    public void transfer(TransferStockCommand command) {
        Stock source = loadStockPort.load(command.from(), command.sku())
                .orElseThrow(() -> new StockNotFoundException(command.from(), command.sku()));
        Stock destination = loadStockPort.load(command.to(), command.sku())
                .orElseGet(() -> Stock.empty(command.to(), command.sku()));

        source.transferTo(destination, command.quantity());

        saveStockPort.save(source);
        saveStockPort.save(destination);
    }
}
