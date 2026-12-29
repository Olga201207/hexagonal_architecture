package com.example.inventory.chapter03.application.port.out;

import com.example.inventory.chapter03.domain.Stock;

public interface SaveStockPort {

    void save(Stock stock);
}
