package com.example.inventory.chapter10.stock.application.port.in;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.StockId;

public interface ReceiveStockUseCase {

    /** 입고한다. */
    void receive(StockId stockId, Quantity quantity);
}
