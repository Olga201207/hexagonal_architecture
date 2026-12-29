package com.example.inventory.chapter09.freight.adapter.out.rate;

import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/** 주소가 없으면 앱이 뜨지 않는다. 첫 요청이 와서야 설정 누락을 알게 되는 일을 막는다. */
@Validated
@ConfigurationProperties("inventory.freight.carrier-api")
record CarrierApiProperties(
        @NotNull(message = "운송사 API 주소가 필요합니다") URI baseUrl,
        @DefaultValue("1s") Duration connectTimeout,
        @DefaultValue("2s") Duration readTimeout) {
}
