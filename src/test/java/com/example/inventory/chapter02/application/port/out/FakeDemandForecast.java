package com.example.inventory.chapter02.application.port.out;

import com.example.inventory.chapter02.application.port.in.DemandForecastUnavailableException;
import com.example.inventory.chapter02.domain.DemandForecast;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.WarehouseId;
import java.util.HashMap;
import java.util.Map;

/** 외부 API 대신 끼우는 가짜 구현. 매일 같은 수량이 나간다고 예측한다. */
public class FakeDemandForecast implements LoadDemandForecastPort {

    private final Map<Key, Long> dailyDemands = new HashMap<>();

    public FakeDemandForecast willSellDaily(WarehouseId warehouseId, Sku sku, long dailyDemand) {
        dailyDemands.put(new Key(warehouseId, sku), dailyDemand);
        return this;
    }

    @Override
    public DemandForecast loadForecast(WarehouseId warehouseId, Sku sku, int days) {
        Long dailyDemand = dailyDemands.get(new Key(warehouseId, sku));
        if (dailyDemand == null) {
            throw new DemandForecastUnavailableException("등록하지 않은 품목: " + sku.value(), null);
        }
        return new DemandForecast(new Quantity(dailyDemand * days));
    }

    private record Key(WarehouseId warehouseId, Sku sku) {
    }
}
