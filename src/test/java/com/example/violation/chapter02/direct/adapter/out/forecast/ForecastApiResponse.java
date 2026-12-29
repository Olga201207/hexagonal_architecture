package com.example.violation.chapter02.direct.adapter.out.forecast;

import java.math.BigDecimal;
import java.util.List;

public record ForecastApiResponse(List<Daily> daily_fcst) {

    public record Daily(BigDecimal fcst_qty) {
    }
}
