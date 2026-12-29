package com.example.inventory.chapter02.adapter.out.forecast;

import com.example.inventory.chapter02.application.port.in.DemandForecastUnavailableException;
import com.example.inventory.chapter02.application.port.out.LoadDemandForecastPort;
import com.example.inventory.chapter02.domain.DemandForecast;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.WarehouseId;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * 예측 회사의 API를 아는 유일한 클래스. 하루 단위 소수 예측을 기간 전체의 정수 수량으로 바꾼다.
 *
 * <p>주소와 시간 제한은 넘겨받는 RestClient에 설정한다. 환경별 등록 방법은 9장에 있다.
 */
class ForecastApiAdapter implements LoadDemandForecastPort {

    private final RestClient restClient;

    ForecastApiAdapter(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public DemandForecast loadForecast(WarehouseId warehouseId, Sku sku, int days) {
        try {
            ForecastResponse response = restClient.get()
                    .uri("/v1/forecasts?wh={warehouse}&item={item}&days={days}", warehouseId.value(), sku.value(), days)
                    .retrieve()
                    .body(ForecastResponse.class);
            return toDomain(response, days);
        } catch (RestClientException | IllegalArgumentException | ArithmeticException e) {
            throw new DemandForecastUnavailableException(
                    "수요 예측 조회 실패: %s, %s, %d일".formatted(warehouseId.value(), sku.value(), days), e);
        }
    }

    private static DemandForecast toDomain(ForecastResponse response, int days) {
        // 일부 날짜가 빠진 응답을 그대로 더하면 수요를 적게 잡아 품절로 이어진다.
        if (response == null || response.daily() == null || response.daily().size() != days) {
            throw new IllegalArgumentException("요청한 기간의 예측이 모두 오지 않았습니다");
        }
        BigDecimal total = BigDecimal.ZERO;
        for (DailyForecast day : response.daily()) {
            if (day == null || day.quantity() == null || day.quantity().signum() < 0) {
                throw new IllegalArgumentException("예측 수량이 없거나 음수입니다");
            }
            total = total.add(day.quantity());
        }
        // 하루씩 올림하면 날마다 오차가 쌓이므로 합계에서 한 번만 올림한다.
        return new DemandForecast(new Quantity(total.setScale(0, RoundingMode.CEILING).longValueExact()));
    }

    /** 외부 응답의 모양. private이라 이 클래스 밖에서는 쓸 수 없다. */
    private record ForecastResponse(@JsonProperty("daily_fcst") List<DailyForecast> daily) {
    }

    private record DailyForecast(@JsonProperty("fcst_qty") BigDecimal quantity) {
    }
}
