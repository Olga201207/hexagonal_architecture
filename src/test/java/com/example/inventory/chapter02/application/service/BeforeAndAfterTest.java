package com.example.inventory.chapter02.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.anything;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.example.inventory.chapter02.application.port.in.AdviseReorderCommand;
import com.example.inventory.chapter02.application.port.out.LoadDemandForecastPort;
import com.example.inventory.chapter02.domain.DemandForecast;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.violation.chapter02.direct.adapter.out.forecast.ForecastApiClient;
import com.example.violation.chapter02.direct.domain.ReorderPlanner;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

/** 같은 계산(재고 30개, 예상 수요 100개 → 발주 90개)을 확인하는 데 무엇이 필요한지 비교한다. */
class BeforeAndAfterTest {

    @Test
    void 역전_전에는_계산을_확인하려고_외부_API의_응답까지_흉내_내야_한다() {
        RestClient.Builder builder = RestClient.builder().baseUrl("https://forecast.example.com");
        MockRestServiceServer.bindTo(builder).build()
                .expect(anything())
                .andRespond(withSuccess(
                        "{\"daily_fcst\": [{\"fcst_qty\": 60.0}, {\"fcst_qty\": 40.0}]}", MediaType.APPLICATION_JSON));
        var planner = new ReorderPlanner(new ForecastApiClient(builder.build()));

        assertThat(planner.orderQuantity("SEOUL-1", "KB-87", 30, 2)).isEqualTo(90);
    }

    @Test
    void 역전_후에는_람다_한_줄로_바꿔_끼운다() {
        LoadDemandForecastPort port = (warehouseId, sku, days) -> new DemandForecast(new Quantity(100));
        var service = new AdviseReorderService(port);

        var advice = service.advise(new AdviseReorderCommand(
                new WarehouseId("SEOUL-1"), new Sku("KB-87"), new Quantity(30), 2));

        assertThat(advice.orderQuantity()).isEqualTo(new Quantity(90));
    }
}
