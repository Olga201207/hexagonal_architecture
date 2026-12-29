package com.example.inventory.chapter10.stock.application.port.out;

import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter10.stock.domain.Stock;
import java.util.Optional;

public interface LoadStockPort {

    Optional<Stock> findById(StockId id);
}
