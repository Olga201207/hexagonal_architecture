package com.example.inventory.chapter02.adapter.out.forecast;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.example.inventory.chapter02.application.port.in.DemandForecastUnavailableException;
import com.example.inventory.chapter02.application.port.out.LoadDemandForecastPort;
import com.example.inventory.chapter02.application.port.out.LoadDemandForecastPortContract;
import com.example.inventory.chapter04.domain.Quantity;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.ResponseCreator;
import org.springframework.web.client.RestClient;

/** 포트의 공통 약속에, 이 API에만 있는 변환과 이상한 응답의 검사를 더한다. 실제 통신은 하지 않는다. */
class ForecastApiAdapterTest extends LoadDemandForecastPortContract {

    @Override
    protected LoadDemandForecastPort sellingDaily(long dailyDemand, int days) {
        String daily = String.join(",", Collections.nCopies(days, "{\"fcst_qty\": %d.0}".formatted(dailyDemand)));
        return respondingTo(days, json("{\"daily_fcst\": [" + daily + "]}"));
    }

    @Override
    protected LoadDemandForecastPort knowingNothing() {
        return respondingTo(7, withResourceNotFound());
    }

    @Test
    void 소수_예측은_합계에서_한_번만_올림한다() {
        var port = respondingTo(3, json("""
                {"model": "v7", "daily_fcst": [{"dt": "20270104", "fcst_qty": 1.2}, {"fcst_qty": 1.2}, {"fcst_qty": 1.2}]}
                """));

        // 합계 3.6 → 4. 하루씩 올림하면 6이 된다.
        assertThat(port.loadForecast(SEOUL, KEYBOARD, 3).expectedDemand()).isEqualTo(new Quantity(4));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            "{\"daily_fcst\": [{\"fcst_qty\": 1.0}]}",
            "{\"daily_fcst\": [{\"fcst_qty\": 1.0}, null]}",
            "{\"daily_fcst\": [{\"fcst_qty\": 1.0}, {}]}",
            "{\"daily_fcst\": [{\"fcst_qty\": 1.0}, {\"fcst_qty\": -1.0}]}",
            "{\"daily_fcst\": [{\"fcst_qty\": 1.0}, {\"fcst_qty\": 1e30}]}",
            "점검 중입니다",
    })
    void 쓸_수_없는_응답은_포트의_예외로_바꾼다(String body) {
        assertUnavailable(respondingTo(2, json(body)));
    }

    @Test
    void 서버_오류도_포트의_예외로_바꾼다() {
        assertUnavailable(respondingTo(2, withServerError()));
    }

    private static void assertUnavailable(LoadDemandForecastPort port) {
        assertThatThrownBy(() -> port.loadForecast(SEOUL, KEYBOARD, 2))
                .isInstanceOf(DemandForecastUnavailableException.class);
    }

    private static ResponseCreator json(String body) {
        return withSuccess(body, MediaType.APPLICATION_JSON);
    }

    private static LoadDemandForecastPort respondingTo(int days, ResponseCreator response) {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://forecast.example.com");
        MockRestServiceServer.bindTo(builder).build()
                .expect(requestTo("https://forecast.example.com/v1/forecasts?wh=SEOUL-1&item=KB-87&days=" + days))
                .andRespond(response);
        return new ForecastApiAdapter(builder.build());
    }
}
