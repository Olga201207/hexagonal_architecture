package com.example.inventory.chapter09.freight.application.port.in;

import com.example.inventory.chapter09.freight.domain.FreightQuote;

public interface QuoteFreightUseCase {

    /** @throws FreightRateUnavailableException 요율을 가져오지 못했을 때. 견적은 저장되지 않는다. */
    FreightQuote quote(QuoteFreightCommand command);
}
