package com.example.violation.chapter02.modelmoved.domain;

import com.example.violation.chapter02.modelmoved.adapter.out.forecast.ForecastApiClient;

/** 모델만 도메인으로 옮긴 상태. 응답 모양은 몰라도 되지만 여전히 클라이언트를 부른다. */
public class ReorderPlanner {

    private final ForecastApiClient forecastApiClient;

    public ReorderPlanner(ForecastApiClient forecastApiClient) {
        this.forecastApiClient = forecastApiClient;
    }

    public long orderQuantity(String warehouseId, String sku, long onHand, int days) {
        DemandForecast forecast = forecastApiClient.fetch(warehouseId, sku, days);
        long target = forecast.expectedDemand() + Math.ceilDiv(forecast.expectedDemand(), 5L);
        return Math.max(0, target - onHand);
    }
}
