package com.example.inventory.chapter09.freight.adapter.out.rate;

import com.example.inventory.chapter09.freight.application.port.out.LoadFreightRatePort;
import com.example.inventory.chapter09.freight.domain.FreightRate;
import java.net.http.HttpClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/**
 * 자바 컨피그 방식. 어댑터에 어노테이션을 붙이지 않고, 환경에 맞는 구현 하나만 여기서 등록한다.
 * 가짜는 local을 켰을 때만 쓴다. 프로파일을 빠뜨린 서버가 가짜 요율로 견적을 내는 일을 막기 위해서다.
 */
@Configuration(proxyBeanMethods = false)
class FreightRateConfiguration {

    @Configuration(proxyBeanMethods = false)
    @Profile("local")
    static class Local {

        @Bean
        LoadFreightRatePort fixedFreightRateAdapter() {
            return new FixedFreightRateAdapter(new FreightRate(150));
        }
    }

    @Configuration(proxyBeanMethods = false)
    @Profile("!local")
    @EnableConfigurationProperties(CarrierApiProperties.class)
    static class CarrierApi {

        @Bean
        LoadFreightRatePort carrierApiFreightRateAdapter(CarrierApiProperties properties) {
            JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(
                    HttpClient.newBuilder().connectTimeout(properties.connectTimeout()).build());
            requestFactory.setReadTimeout(properties.readTimeout());
            return new CarrierApiFreightRateAdapter(RestClient.builder()
                    .baseUrl(properties.baseUrl())
                    .requestFactory(requestFactory)
                    .build());
        }
    }
}
