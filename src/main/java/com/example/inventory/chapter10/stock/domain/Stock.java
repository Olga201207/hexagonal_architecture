package com.example.inventory.chapter10.stock.domain;

import com.example.inventory.chapter04.domain.InsufficientStockException;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.StockId;
import java.util.Objects;

/** 재고. 수량이 재주문점까지 내려가면 "부족하다"고 판단하지만, 그다음에 무엇을 할지는 모른다. */
public class Stock {

    private final StockId id;
    private final Quantity reorderPoint;
    private Quantity onHand;

    private Stock(StockId id, Quantity onHand, Quantity reorderPoint) {
        this.id = Objects.requireNonNull(id, "id");
        this.onHand = Objects.requireNonNull(onHand, "onHand");
        this.reorderPoint = Objects.requireNonNull(reorderPoint, "reorderPoint");
        if (reorderPoint.isZero()) {
            throw new IllegalArgumentException("재주문점은 1 이상이어야 합니다");
        }
    }

    public static Stock restore(StockId id, Quantity onHand, Quantity reorderPoint) {
        return new Stock(id, onHand, reorderPoint);
    }

    public void ship(Quantity quantity) {
        if (onHand.isLessThan(quantity)) {
            throw new InsufficientStockException(id, quantity, onHand);
        }
        onHand = onHand.minus(quantity);
    }

    public void receive(Quantity quantity) {
        onHand = onHand.plus(quantity);
    }

    public boolean isLow() {
        return !reorderPoint.isLessThan(onHand);
    }

    public StockId id() {
        return id;
    }

    public Quantity onHand() {
        return onHand;
    }

    public Quantity reorderPoint() {
        return reorderPoint;
    }
}
