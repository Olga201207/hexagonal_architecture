package com.example.violation.chapter02.direct.adapter.out.forecast;

import org.springframework.web.client.RestClient;

public class ForecastApiClient {

    private final RestClient restClient;

    public ForecastApiClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public ForecastApiResponse fetch(String warehouseId, String sku, int days) {
        return restClient.get()
                .uri("/v1/forecasts?wh={warehouse}&item={item}&days={days}", warehouseId, sku, days)
                .retrieve()
                .body(ForecastApiResponse.class);
    }
}
