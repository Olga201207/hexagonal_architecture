package com.example.inventory.chapter04.domain;

import java.time.Instant;
import java.util.Objects;

/** 완료된 재고 이동의 기록. 만들어진 뒤에는 바뀌지 않는다. */
public record StockTransfer(
        StockTransferId id,
        IdempotencyKey idempotencyKey,
        Sku sku,
        WarehouseId from,
        WarehouseId to,
        Quantity quantity,
        Instant transferredAt) {

    public StockTransfer {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(idempotencyKey, "idempotencyKey");
        Objects.requireNonNull(sku, "sku");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        Objects.requireNonNull(quantity, "quantity");
        Objects.requireNonNull(transferredAt, "transferredAt");
    }

    /** 같은 멱등키로 다시 들어온 요청이 처음 요청과 같은 내용인지 확인한다. */
    public void ensureSameRequest(Sku sku, WarehouseId from, WarehouseId to, Quantity quantity) {
        boolean same = this.sku.equals(sku)
                && this.from.equals(from)
                && this.to.equals(to)
                && this.quantity.equals(quantity);
        if (!same) {
            throw new IdempotencyKeyConflictException(idempotencyKey);
        }
    }
}
