package com.example.inventory.chapter02.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.inventory.chapter02.application.port.in.AdviseReorderCommand;
import com.example.inventory.chapter02.application.port.in.DemandForecastUnavailableException;
import com.example.inventory.chapter02.application.port.out.FakeDemandForecast;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.WarehouseId;
import org.junit.jupiter.api.Test;

class AdviseReorderServiceTest {

    private static final WarehouseId SEOUL = new WarehouseId("SEOUL-1");
    private static final Sku KEYBOARD = new Sku("KB-87");

    private final FakeDemandForecast forecast = new FakeDemandForecast();
    private final AdviseReorderService service = new AdviseReorderService(forecast);

    @Test
    void 예측한_수요로_보충_수량을_추천한다() {
        forecast.willSellDaily(SEOUL, KEYBOARD, 10);

        var advice = service.advise(new AdviseReorderCommand(SEOUL, KEYBOARD, new Quantity(30), 10));

        assertThat(advice.orderQuantity()).isEqualTo(new Quantity(90));
    }

    @Test
    void 예측이_없으면_추측하지_않고_실패를_알린다() {
        var command = new AdviseReorderCommand(SEOUL, KEYBOARD, new Quantity(30), 10);

        assertThatThrownBy(() -> service.advise(command)).isInstanceOf(DemandForecastUnavailableException.class);
    }
}
