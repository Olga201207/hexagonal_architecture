package com.example.inventory.chapter02.domain;

import com.example.inventory.chapter04.domain.Quantity;
import java.util.Objects;

/** 예상 수요에 안전 재고를 더한 만큼 채우라는 추천. 외부에서 구한 예측은 값으로만 받는다. */
public record ReorderAdvice(Quantity expectedDemand, Quantity safetyStock, Quantity orderQuantity) {

    /** 안전 재고는 예상 수요의 1/5(20%)이다. */
    private static final long SAFETY_STOCK_DIVISOR = 5;

    public ReorderAdvice {
        Objects.requireNonNull(expectedDemand, "expectedDemand");
        Objects.requireNonNull(safetyStock, "safetyStock");
        Objects.requireNonNull(orderQuantity, "orderQuantity");
    }

    public static ReorderAdvice of(Quantity onHand, DemandForecast forecast) {
        Quantity expected = forecast.expectedDemand();
        Quantity safetyStock = new Quantity(Math.ceilDiv(expected.value(), SAFETY_STOCK_DIVISOR));
        Quantity target = expected.plus(safetyStock);
        Quantity order = onHand.isLessThan(target) ? target.minus(onHand) : Quantity.ZERO;
        return new ReorderAdvice(expected, safetyStock, order);
    }
}
