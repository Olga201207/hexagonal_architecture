package com.example.inventory.chapter10.stock.application.port.in;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.StockId;

public interface ShipStockUseCase {

    /** 출고한다. 재고가 재주문점 이하가 되면 StockRanLow를 알린다. */
    void ship(StockId stockId, Quantity quantity);
}
