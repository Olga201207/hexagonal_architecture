package com.example.violation.chapter02.direct.domain;

import com.example.violation.chapter02.direct.adapter.out.forecast.ForecastApiClient;
import com.example.violation.chapter02.direct.adapter.out.forecast.ForecastApiResponse;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** 역전 전: 보충 수량을 정하는 도메인이 외부 API의 클라이언트와 응답 모양을 직접 안다. */
public class ReorderPlanner {

    private final ForecastApiClient forecastApiClient;

    public ReorderPlanner(ForecastApiClient forecastApiClient) {
        this.forecastApiClient = forecastApiClient;
    }

    public long orderQuantity(String warehouseId, String sku, long onHand, int days) {
        ForecastApiResponse response = forecastApiClient.fetch(warehouseId, sku, days);
        // 예측 회사가 필드 이름이나 단위를 바꾸면 업무 규칙이 있는 이 클래스를 고쳐야 한다.
        long expected = response.daily_fcst().stream()
                .map(ForecastApiResponse.Daily::fcst_qty)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(0, RoundingMode.CEILING)
                .longValueExact();
        long target = expected + Math.ceilDiv(expected, 5L);
        return Math.max(0, target - onHand);
    }
}
