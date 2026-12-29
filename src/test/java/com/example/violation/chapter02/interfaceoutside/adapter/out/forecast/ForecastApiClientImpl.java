package com.example.violation.chapter02.interfaceoutside.adapter.out.forecast;

public class ForecastApiClientImpl implements ForecastApiClient {

    @Override
    public long fetchExpectedDemand(String warehouseId, String sku, int days) {
        throw new UnsupportedOperationException("의존 방향만 보여 주는 코드");
    }
}
