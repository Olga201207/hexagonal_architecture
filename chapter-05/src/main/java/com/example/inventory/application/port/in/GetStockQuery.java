package com.example.inventory.application.port.in;

import com.example.inventory.domain.Quantity;
import com.example.inventory.domain.Sku;
import com.example.inventory.domain.WarehouseId;

/** 상태를 바꾸지 않는 조회용 인커밍 포트. */
public interface GetStockQuery {

    /** @throws com.example.inventory.domain.StockNotFoundException 창고에 해당 재고가 없을 때 */
    Quantity getQuantity(WarehouseId warehouseId, Sku sku);
}
