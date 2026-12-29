package com.example.inventory.chapter10.stock.application.port.out;

import com.example.inventory.chapter10.stock.domain.Stock;

public interface SaveStockPort {

    void save(Stock stock);
}
