package com.example.inventory.chapter02.application.port.out;

import com.example.inventory.chapter02.application.port.in.DemandForecastUnavailableException;
import com.example.inventory.chapter02.domain.DemandForecast;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.WarehouseId;

/**
 * 의존성을 뒤집는 지점. 필요한 쪽(애플리케이션)이 인터페이스를 가지고, 바깥의 어댑터가 구현한다.
 * 그래서 이름과 타입이 예측 회사의 API가 아니라 재고 업무의 말로 되어 있다.
 */
public interface LoadDemandForecastPort {

    /** @throws DemandForecastUnavailableException 예측을 가져오지 못했거나 쓸 수 없는 값일 때 */
    DemandForecast loadForecast(WarehouseId warehouseId, Sku sku, int days);
}
