package com.example.inventory.chapter04.application.port.out;

import com.example.inventory.chapter04.domain.Stock;
import com.example.inventory.chapter04.domain.StockId;
import java.util.Optional;

public interface LoadStockPort {

    Optional<Stock> findById(StockId id);

    /** 트랜잭션이 끝날 때까지 다른 트랜잭션이 이 재고를 바꾸지 못하게 잠그고 최신 상태를 읽는다. */
    Optional<Stock> findByIdForUpdate(StockId id);
}
