package com.example.inventory.chapter07.domain;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.StockId;
import java.util.Objects;

/** 실사 대상인 재고. "차이가 장부 수량의 10%를 넘으면 자동으로 고치지 않는다"는 규칙을 지킨다. */
public class CountedStock {

    private static final long TOLERANCE_DIVISOR = 10;

    private final StockId id;
    private Quantity onHand;

    private CountedStock(StockId id, Quantity onHand) {
        this.id = Objects.requireNonNull(id, "id");
        this.onHand = Objects.requireNonNull(onHand, "onHand");
    }

    /** 저장된 상태에서 되살린다. */
    public static CountedStock restore(StockId id, Quantity onHand) {
        return new CountedStock(id, onHand);
    }

    /** 센 수량을 반영한다. 결과가 {@link CountOutcome#ADJUSTED}일 때만 상태가 바뀐다. */
    public CountOutcome apply(Quantity counted) {
        if (onHand.equals(counted)) {
            return CountOutcome.MATCHED;
        }
        long difference = Math.abs(onHand.value() - counted.value());
        // 차이에 10을 곱하면 큰 수량에서 넘칠 수 있어 장부 수량을 나눈다. 정수라서 두 식의 결과는 같다.
        if (difference > onHand.value() / TOLERANCE_DIVISOR) {
            return CountOutcome.RECOUNT_REQUIRED;
        }
        onHand = counted;
        return CountOutcome.ADJUSTED;
    }

    public StockId id() {
        return id;
    }

    public Quantity onHand() {
        return onHand;
    }
}
