package com.example.inventory.chapter04.domain;

import java.util.Objects;

/** 한 창고가 보유한 한 SKU의 재고. "보유 수량보다 많이 내보낼 수 없다"는 규칙을 지킨다. */
public class Stock {

    private final StockId id;
    private Quantity onHand;

    private Stock(StockId id, Quantity onHand) {
        this.id = Objects.requireNonNull(id, "id");
        this.onHand = Objects.requireNonNull(onHand, "onHand");
    }

    /** 저장된 상태에서 되살린다. */
    public static Stock restore(StockId id, Quantity onHand) {
        return new Stock(id, onHand);
    }

    /** 다른 창고로 내보낸다. */
    public void ship(Quantity quantity) {
        if (onHand.isLessThan(quantity)) {
            throw new InsufficientStockException(id, quantity, onHand);
        }
        onHand = onHand.minus(quantity);
    }

    /** 다른 창고에서 받는다. */
    public void receive(Quantity quantity) {
        onHand = onHand.plus(quantity);
    }

    public StockId id() {
        return id;
    }

    public Quantity onHand() {
        return onHand;
    }
}
