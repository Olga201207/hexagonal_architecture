package com.example.inventory.chapter04.domain;

import java.util.Comparator;
import java.util.Objects;

/** 재고의 식별자. 같은 SKU라도 창고가 다르면 다른 재고다. 정렬 순서는 락을 잡는 순서로 쓰인다. */
public record StockId(WarehouseId warehouseId, Sku sku) implements Comparable<StockId> {

    private static final Comparator<StockId> ORDER =
            Comparator.comparing(StockId::warehouseId).thenComparing(StockId::sku);

    public StockId {
        Objects.requireNonNull(warehouseId, "warehouseId");
        Objects.requireNonNull(sku, "sku");
    }

    @Override
    public int compareTo(StockId other) {
        return ORDER.compare(this, other);
    }
}
