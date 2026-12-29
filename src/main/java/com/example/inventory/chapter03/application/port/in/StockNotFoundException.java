package com.example.inventory.chapter03.application.port.in;

import com.example.inventory.chapter03.domain.Sku;
import com.example.inventory.chapter03.domain.WarehouseId;

/** 유스케이스의 호출자가 처리해야 하므로 인커밍 포트의 일부로 공개한다. */
public class StockNotFoundException extends RuntimeException {

    public StockNotFoundException(WarehouseId warehouseId, Sku sku) {
        super("창고 %d에 %s 재고가 없습니다".formatted(warehouseId.value(), sku.value()));
    }
}
