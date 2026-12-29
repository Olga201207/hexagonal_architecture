package com.example.inventory.chapter10.replenishment.adapter.in.event;

import com.example.inventory.chapter10.replenishment.application.port.in.RequestReplenishmentUseCase;
import com.example.inventory.chapter10.stock.application.event.StockRanLow;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** 재고 기능의 이벤트를 보충 발주 유스케이스 호출로 바꾼다. 출고와 같은 트랜잭션에서 바로 실행된다. */
@Component
class StockRanLowListener {

    private final RequestReplenishmentUseCase requestReplenishmentUseCase;

    StockRanLowListener(RequestReplenishmentUseCase requestReplenishmentUseCase) {
        this.requestReplenishmentUseCase = requestReplenishmentUseCase;
    }

    @EventListener
    void on(StockRanLow event) {
        requestReplenishmentUseCase.request(event.stockId(), event.onHand(), event.reorderPoint());
    }
}
