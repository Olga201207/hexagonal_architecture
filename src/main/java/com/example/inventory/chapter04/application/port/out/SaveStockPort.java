package com.example.inventory.chapter04.application.port.out;

import com.example.inventory.chapter04.domain.Stock;

public interface SaveStockPort {

    void save(Stock stock);
}
