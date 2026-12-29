package com.example.inventory.chapter09.freight.application.port.out;

import com.example.inventory.chapter09.freight.domain.FreightQuote;

public interface SaveFreightQuotePort {

    void save(FreightQuote quote);
}
