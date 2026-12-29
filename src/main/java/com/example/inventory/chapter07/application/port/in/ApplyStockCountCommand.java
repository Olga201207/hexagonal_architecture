package com.example.inventory.chapter07.application.port.in;

import com.example.inventory.chapter04.application.port.in.InvalidCommandException;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.WarehouseId;
import java.util.Map;

/** 한 창고의 실사 결과. SKU마다 센 수량이 하나씩 있다. */
public record ApplyStockCountCommand(WarehouseId warehouseId, Map<Sku, Quantity> counted) {

    public ApplyStockCountCommand {
        if (warehouseId == null) {
            throw new InvalidCommandException("창고가 필요합니다");
        }
        if (counted == null || counted.isEmpty()) {
            throw new InvalidCommandException("센 수량이 하나 이상 필요합니다");
        }
        counted = Map.copyOf(counted);
    }
}
