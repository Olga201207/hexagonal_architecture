package com.example.inventory.chapter09.freight.adapter.out.rate;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter09.freight.application.port.in.FreightRateUnavailableException;
import com.example.inventory.chapter09.freight.application.port.out.LoadFreightRatePort;
import com.example.inventory.chapter09.freight.domain.FreightRate;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** 운송사 API에서 요율을 가져온다. 통신 실패와 쓸 수 없는 응답을 모두 하나의 예외로 바꾼다. */
class CarrierApiFreightRateAdapter implements LoadFreightRatePort {

    private final RestClient restClient;

    CarrierApiFreightRateAdapter(RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public FreightRate loadRate(WarehouseId from, WarehouseId to) {
        try {
            RateResponse response = restClient.get()
                    .uri("/rates?from={from}&to={to}", from.value(), to.value())
                    .retrieve()
                    .body(RateResponse.class);
            if (response == null || response.wonPerUnit() == null) {
                throw new IllegalArgumentException("응답에 요율이 없습니다");
            }
            return new FreightRate(response.wonPerUnit());
        } catch (RestClientException | IllegalArgumentException e) {
            throw new FreightRateUnavailableException(
                    "운송사 요율 조회 실패: %s -> %s".formatted(from.value(), to.value()), e);
        }
    }

    record RateResponse(Long wonPerUnit) {
    }
}
