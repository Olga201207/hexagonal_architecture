package com.example.inventory.chapter07.application.port.in;

import com.example.inventory.chapter04.domain.StockNotFoundException;

public interface ApplyStockCountUseCase {

    /**
     * 한 창고에서 직접 센 수량을 장부에 반영한다. 차이가 큰 SKU는 고치지 않고 결과로 알린다.
     *
     * @throws StockNotFoundException 창고가 취급하지 않는 SKU가 하나라도 있을 때. 이때는 아무것도 고치지 않는다.
     */
    ApplyStockCountResult apply(ApplyStockCountCommand command);
}
