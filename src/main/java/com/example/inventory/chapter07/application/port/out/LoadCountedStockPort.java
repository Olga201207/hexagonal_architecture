package com.example.inventory.chapter07.application.port.out;

import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter07.domain.CountedStock;
import java.util.List;
import java.util.Optional;

/** 두 메서드 모두 트랜잭션이 끝날 때까지 읽은 재고를 잠근다. */
public interface LoadCountedStockPort {

    Optional<CountedStock> findByIdForUpdate(StockId id);

    /** 주어진 순서대로 잠근다. 없는 재고는 결과에서 빠진다. */
    List<CountedStock> findAllByIdForUpdate(List<StockId> ids);
}
