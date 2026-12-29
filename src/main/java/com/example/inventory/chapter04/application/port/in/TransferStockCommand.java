package com.example.inventory.chapter04.application.port.in;

import com.example.inventory.chapter04.domain.IdempotencyKey;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.WarehouseId;

/** 재고 이동 요청. 생성에 성공했다면 유스케이스를 실행할 수 있는 입력이다. */
public record TransferStockCommand(
        IdempotencyKey idempotencyKey,
        Sku sku,
        WarehouseId from,
        WarehouseId to,
        Quantity quantity) {

    public TransferStockCommand {
        requirePresent(idempotencyKey, "멱등키");
        requirePresent(sku, "SKU");
        requirePresent(from, "출고 창고");
        requirePresent(to, "입고 창고");
        requirePresent(quantity, "수량");
        if (quantity.isZero()) {
            throw new InvalidCommandException("이동 수량은 1 이상이어야 합니다");
        }
        if (from.equals(to)) {
            throw new InvalidCommandException("출고 창고와 입고 창고가 같을 수 없습니다: " + from.value());
        }
    }

    private static void requirePresent(Object value, String name) {
        if (value == null) {
            throw new InvalidCommandException(name + "이(가) 필요합니다");
        }
    }
}
