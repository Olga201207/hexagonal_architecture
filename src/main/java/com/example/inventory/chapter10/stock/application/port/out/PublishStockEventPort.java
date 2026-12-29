package com.example.inventory.chapter10.stock.application.port.out;

import com.example.inventory.chapter10.stock.application.event.StockRanLow;

public interface PublishStockEventPort {

    void publish(StockRanLow event);
}
