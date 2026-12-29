package com.example.inventory.chapter03.domain;

import java.util.Objects;

/** 한 창고가 보유한 한 SKU의 재고. */
public class Stock {

    private final WarehouseId warehouseId;
    private final Sku sku;
    private Quantity onHand;

    public Stock(WarehouseId warehouseId, Sku sku, Quantity onHand) {
        this.warehouseId = Objects.requireNonNull(warehouseId);
        this.sku = Objects.requireNonNull(sku);
        this.onHand = Objects.requireNonNull(onHand);
    }

    public static Stock empty(WarehouseId warehouseId, Sku sku) {
        return new Stock(warehouseId, sku, Quantity.ZERO);
    }

    /** 두 창고의 수량 합은 이동 전후로 같다. */
    public void transferTo(Stock destination, Quantity quantity) {
        if (!sku.equals(destination.sku)) {
            throw new IllegalArgumentException("서로 다른 SKU 사이에는 재고를 옮길 수 없습니다");
        }
        if (warehouseId.equals(destination.warehouseId)) {
            throw new IllegalArgumentException("같은 창고로는 재고를 옮길 수 없습니다");
        }
        if (quantity.isZero()) {
            throw new IllegalArgumentException("이동 수량은 1 이상이어야 합니다");
        }
        if (onHand.isLessThan(quantity)) {
            throw new InsufficientStockException(warehouseId, sku, onHand, quantity);
        }
        Quantity increased = destination.onHand.plus(quantity);
        onHand = onHand.minus(quantity);
        destination.onHand = increased;
    }

    public WarehouseId warehouseId() {
        return warehouseId;
    }

    public Sku sku() {
        return sku;
    }

    public Quantity onHand() {
        return onHand;
    }
}
