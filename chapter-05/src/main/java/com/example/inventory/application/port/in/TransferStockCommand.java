package com.example.inventory.application.port.in;

import com.example.inventory.domain.IdempotencyKey;
import com.example.inventory.domain.Quantity;
import com.example.inventory.domain.Sku;
import com.example.inventory.domain.WarehouseId;

/** 웹이 아닌 진입점(컨슈머, 스케줄러)에서 만들어도 같은 검증을 거친다. */
public record TransferStockCommand(
        IdempotencyKey idempotencyKey,
        Sku sku,
        WarehouseId from,
        WarehouseId to,
        Quantity quantity
) {

    public TransferStockCommand {
        if (idempotencyKey == null || sku == null || from == null || to == null || quantity == null) {
            throw new InvalidCommandException("재고 이동에 필요한 값이 빠졌습니다.");
        }
        if (quantity.isZero()) {
            throw new InvalidCommandException("이동 수량은 1 이상이어야 합니다.");
        }
        if (from.equals(to)) {
            throw new InvalidCommandException("출발 창고와 도착 창고는 달라야 합니다.");
        }
    }
}
