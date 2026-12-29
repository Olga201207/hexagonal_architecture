package com.example.inventory.chapter07.external;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.okJson;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.http.Fault;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter09.freight.application.port.in.FreightRateUnavailableException;
import com.example.inventory.chapter09.freight.application.port.out.LoadFreightRatePort;
import com.example.inventory.chapter09.freight.domain.FreightRate;
import java.time.Duration;
import java.util.function.Consumer;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 9장의 운송사 API 어댑터를 진짜 HTTP로 부른다. 9장 테스트의 MockRestServiceServer는 통신을 하지 않아
 * 시간 제한과 끊어진 연결을 확인할 수 없다. 9장의 설정을 그대로 써서 시간 제한이 실제로 걸리는지도 함께 본다.
 */
@Tag("integration")
@Timeout(10)
class CarrierApiOverHttpTest {

    /** 응답 시간 제한보다 충분히 길어, 제한이 없으면 테스트의 시간 제한에 걸린다. */
    private static final int TOO_SLOW_MILLIS = 20_000;

    @RegisterExtension
    static final WireMockExtension CARRIER = WireMockExtension.newInstance()
            .options(wireMockConfig().dynamicPort())
            .build();

    @Test
    void 요청을_약속한_모양으로_보내고_응답을_요율로_바꾼다() {
        CARRIER.stubFor(get(urlPathEqualTo("/rates"))
                .withQueryParam("from", equalTo("SEOUL-1"))
                .withQueryParam("to", equalTo("BUSAN-1"))
                .willReturn(okJson("{\"wonPerUnit\": 230}")));

        withAdapter(port -> assertThat(loadRate(port)).isEqualTo(new FreightRate(230)));
    }

    @Test
    void 응답이_늦으면_기다리지_않고_포트의_예외로_바꾼다() {
        respond(okJson("{\"wonPerUnit\": 230}").withFixedDelay(TOO_SLOW_MILLIS));

        withAdapter(CarrierApiOverHttpTest::assertUnavailable);
    }

    @Test
    void 본문이_조금씩_늦게_와도_포트의_예외로_바꾼다() {
        respond(okJson("{\"wonPerUnit\": 230}").withChunkedDribbleDelay(5, TOO_SLOW_MILLIS));

        withAdapter(CarrierApiOverHttpTest::assertUnavailable);
    }

    @Test
    void 연결이_끊기면_포트의_예외로_바꾼다() {
        respond(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER));

        withAdapter(CarrierApiOverHttpTest::assertUnavailable);
    }

    private static void respond(ResponseDefinitionBuilder response) {
        CARRIER.stubFor(get(urlPathEqualTo("/rates")).willReturn(response));
    }

    private static void assertUnavailable(LoadFreightRatePort port) {
        assertThatThrownBy(() -> loadRate(port)).isInstanceOf(FreightRateUnavailableException.class);
    }

    private static FreightRate loadRate(LoadFreightRatePort port) {
        return port.loadRate(new WarehouseId("SEOUL-1"), new WarehouseId("BUSAN-1"));
    }

    private static void withAdapter(Consumer<LoadFreightRatePort> test) {
        new ApplicationContextRunner()
                .withUserConfiguration(CarrierAdapterOnly.class)
                .withPropertyValues(
                        "inventory.freight.carrier-api.base-url=" + CARRIER.baseUrl(),
                        "inventory.freight.carrier-api.read-timeout=" + Duration.ofMillis(300))
                .run(context -> test.accept(context.getBean(LoadFreightRatePort.class)));
    }

    /** 9장의 어댑터와 설정은 package-private이라 패키지를 지정해 스캔한다. */
    @Configuration(proxyBeanMethods = false)
    @ComponentScan("com.example.inventory.chapter09.freight.adapter.out.rate")
    static class CarrierAdapterOnly {
    }
}
