package com.example.inventory.chapter04.application.port.in;

import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.StockNotFoundException;

/** 상태를 바꾸지 않는 조회. 유스케이스와 이름으로 구분한다. */
public interface GetStockLevelQuery {

    /** @throws StockNotFoundException 창고가 그 SKU를 취급하지 않을 때 */
    StockLevel getStockLevel(StockId stockId);
}
