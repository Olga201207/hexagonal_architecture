package com.example.inventory.chapter02.domain;

import com.example.inventory.chapter04.domain.Quantity;
import java.util.Objects;

/** 앞으로 정해진 기간에 나갈 것으로 예상하는 수량. 누가 어떻게 예측했는지는 모른다. */
public record DemandForecast(Quantity expectedDemand) {

    public DemandForecast {
        Objects.requireNonNull(expectedDemand, "expectedDemand");
    }
}
