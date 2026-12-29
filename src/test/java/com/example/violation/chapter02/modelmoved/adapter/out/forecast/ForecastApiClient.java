package com.example.violation.chapter02.modelmoved.adapter.out.forecast;

import com.example.violation.chapter02.modelmoved.domain.DemandForecast;

/** 도메인의 모델을 돌려주려고 도메인을 import한다. 도메인도 이 클래스를 import하므로 순환이 생긴다. */
public class ForecastApiClient {

    public DemandForecast fetch(String warehouseId, String sku, int days) {
        throw new UnsupportedOperationException("의존 방향만 보여 주는 코드");
    }
}
