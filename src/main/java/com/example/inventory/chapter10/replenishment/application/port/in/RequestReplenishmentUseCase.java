package com.example.inventory.chapter10.replenishment.application.port.in;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.StockId;

public interface RequestReplenishmentUseCase {

    /** 보충을 발주한다. 아직 입고하지 않은 발주가 있으면 아무것도 하지 않는다. */
    void request(StockId stockId, Quantity onHand, Quantity reorderPoint);
}
