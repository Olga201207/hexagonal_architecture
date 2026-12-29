package com.example.violation.chapter02.interfaceoutside.adapter.out.forecast;

public interface ForecastApiClient {

    long fetchExpectedDemand(String warehouseId, String sku, int days);
}
