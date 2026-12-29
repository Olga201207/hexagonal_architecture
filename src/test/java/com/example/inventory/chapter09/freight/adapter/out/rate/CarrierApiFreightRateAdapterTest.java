package com.example.inventory.chapter09.freight.adapter.out.rate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter09.freight.application.port.in.FreightRateUnavailableException;
import com.example.inventory.chapter09.freight.domain.FreightRate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.client.ResponseCreator;
import org.springframework.web.client.RestClient;

class CarrierApiFreightRateAdapterTest {

    private final RestClient.Builder builder = RestClient.builder().baseUrl("https://carrier.example.com");
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final CarrierApiFreightRateAdapter adapter = new CarrierApiFreightRateAdapter(builder.build());

    @Test
    void 응답을_요율로_바꾼다() {
        respond(withSuccess("{\"wonPerUnit\": 230}", MediaType.APPLICATION_JSON));

        assertThat(loadRate()).isEqualTo(new FreightRate(230));
        server.verify();
    }

    @Test
    void 서버_오류를_포트의_예외로_바꾼다() {
        respond(withServerError());

        assertThatThrownBy(this::loadRate).isInstanceOf(FreightRateUnavailableException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"wonPerUnit\": 0}", "깨진 JSON", ""})
    void 쓸_수_없는_응답도_포트의_예외로_바꾼다(String body) {
        respond(withSuccess(body, MediaType.APPLICATION_JSON));

        assertThatThrownBy(this::loadRate).isInstanceOf(FreightRateUnavailableException.class);
    }

    private void respond(ResponseCreator response) {
        server.expect(requestTo("https://carrier.example.com/rates?from=SEOUL-1&to=BUSAN-1")).andRespond(response);
    }

    private FreightRate loadRate() {
        return adapter.loadRate(new WarehouseId("SEOUL-1"), new WarehouseId("BUSAN-1"));
    }
}
