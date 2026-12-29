package com.example.inventory.chapter06.application.port.out;

import com.example.inventory.chapter04.domain.WarehouseId;
import java.util.List;

/** 화면용 조회. 규칙을 실행하지 않으므로 도메인 모델을 만들지 않는다. */
public interface LoadStockSummariesPort {

    /** @param afterSku 이 SKU 다음부터 조회한다. 첫 페이지는 빈 문자열이다. */
    List<StockSummary> loadSummaries(WarehouseId warehouseId, String afterSku, int limit);
}
