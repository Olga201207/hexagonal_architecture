package com.example.inventory.application.port.out;

import com.example.inventory.domain.Stock;

public interface SaveStockPort {

    void save(Stock stock);
}
