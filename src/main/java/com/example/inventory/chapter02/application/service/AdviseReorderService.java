package com.example.inventory.chapter02.application.service;

import com.example.inventory.chapter02.application.port.in.AdviseReorderCommand;
import com.example.inventory.chapter02.application.port.in.AdviseReorderUseCase;
import com.example.inventory.chapter02.application.port.out.LoadDemandForecastPort;
import com.example.inventory.chapter02.domain.DemandForecast;
import com.example.inventory.chapter02.domain.ReorderAdvice;
import org.springframework.stereotype.Service;

/** 바깥에서 값을 구하는 일은 서비스가, 그 값으로 판단하는 일은 도메인이 맡는다. */
@Service
class AdviseReorderService implements AdviseReorderUseCase {

    private final LoadDemandForecastPort loadDemandForecastPort;

    AdviseReorderService(LoadDemandForecastPort loadDemandForecastPort) {
        this.loadDemandForecastPort = loadDemandForecastPort;
    }

    @Override
    public ReorderAdvice advise(AdviseReorderCommand command) {
        DemandForecast forecast =
                loadDemandForecastPort.loadForecast(command.warehouseId(), command.sku(), command.days());
        return ReorderAdvice.of(command.onHand(), forecast);
    }
}
