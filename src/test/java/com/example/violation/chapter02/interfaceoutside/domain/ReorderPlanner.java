package com.example.violation.chapter02.interfaceoutside.domain;

import com.example.violation.chapter02.interfaceoutside.adapter.out.forecast.ForecastApiClient;

/** 인터페이스에 의존하지만 그 인터페이스가 바깥에 있어, 의존 방향은 역전 전과 같다. */
public class ReorderPlanner {

    private final ForecastApiClient forecastApiClient;

    public ReorderPlanner(ForecastApiClient forecastApiClient) {
        this.forecastApiClient = forecastApiClient;
    }

    public long orderQuantity(String warehouseId, String sku, long onHand, int days) {
        long expected = forecastApiClient.fetchExpectedDemand(warehouseId, sku, days);
        return Math.max(0, expected + Math.ceilDiv(expected, 5L) - onHand);
    }
}
