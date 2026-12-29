package com.example.inventory.chapter10.replenishment.domain;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.StockId;
import java.util.Objects;

/** 부족한 재고를 채우는 발주. 한 번만 입고할 수 있다. */
public class ReplenishmentOrder {

    private final ReplenishmentOrderId id;
    private final StockId stockId;
    private final Quantity quantity;
    private boolean received;

    private ReplenishmentOrder(ReplenishmentOrderId id, StockId stockId, Quantity quantity, boolean received) {
        this.id = Objects.requireNonNull(id, "id");
        this.stockId = Objects.requireNonNull(stockId, "stockId");
        this.quantity = Objects.requireNonNull(quantity, "quantity");
        this.received = received;
    }

    /** 재주문점의 두 배까지 채울 만큼 발주한다. */
    public static ReplenishmentOrder place(StockId stockId, Quantity onHand, Quantity reorderPoint) {
        var target = reorderPoint.plus(reorderPoint);
        return new ReplenishmentOrder(ReplenishmentOrderId.newId(), stockId, target.minus(onHand), false);
    }

    public static ReplenishmentOrder restore(
            ReplenishmentOrderId id, StockId stockId, Quantity quantity, boolean received) {
        return new ReplenishmentOrder(id, stockId, quantity, received);
    }

    public void receive() {
        if (received) {
            throw new ReplenishmentAlreadyReceivedException(id);
        }
        received = true;
    }

    public ReplenishmentOrderId id() {
        return id;
    }

    public StockId stockId() {
        return stockId;
    }

    public Quantity quantity() {
        return quantity;
    }

    public boolean isReceived() {
        return received;
    }
}
