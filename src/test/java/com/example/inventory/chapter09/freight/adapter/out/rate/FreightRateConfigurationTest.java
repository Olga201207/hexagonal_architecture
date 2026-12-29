package com.example.inventory.chapter09.freight.adapter.out.rate;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.inventory.chapter09.freight.application.port.out.LoadFreightRatePort;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

@Tag("integration")
class FreightRateConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(FreightRateConfiguration.class);

    @Test
    void local에서는_가짜_어댑터만_등록된다() {
        runner.withPropertyValues("spring.profiles.active=local").run(context ->
                assertThat(context.getBean(LoadFreightRatePort.class)).isInstanceOf(FixedFreightRateAdapter.class));
    }

    @Test
    void local이_아니면_실제_어댑터만_등록된다() {
        runner.withPropertyValues("inventory.freight.carrier-api.base-url=https://carrier.example.com").run(context ->
                assertThat(context.getBean(LoadFreightRatePort.class))
                        .isInstanceOf(CarrierApiFreightRateAdapter.class));
    }

    @Test
    void 프로파일도_API_주소도_없으면_앱이_뜨지_않는다() {
        runner.run(context -> assertThat(context).getFailure()
                .rootCause().hasMessageContaining("운송사 API 주소가 필요합니다"));
    }
}
