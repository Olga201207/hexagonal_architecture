package com.example.inventory.chapter04.application.port.out;

import com.example.inventory.chapter04.domain.IdempotencyKeyConflictException;
import com.example.inventory.chapter04.domain.StockTransfer;

public interface SaveStockTransferPort {

    /**
     * 새 이동 기록을 저장한다. 구현체는 멱등키의 유일성을 저장소의 제약으로 보장해야 한다.
     *
     * @throws IdempotencyKeyConflictException 같은 멱등키의 기록이 이미 있을 때
     */
    void save(StockTransfer transfer);
}
