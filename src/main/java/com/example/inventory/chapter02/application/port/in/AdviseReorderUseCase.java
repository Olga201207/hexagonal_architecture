package com.example.inventory.chapter02.application.port.in;

import com.example.inventory.chapter02.domain.ReorderAdvice;

public interface AdviseReorderUseCase {

    /** @throws DemandForecastUnavailableException 수요 예측을 가져오지 못했을 때 */
    ReorderAdvice advise(AdviseReorderCommand command);
}
