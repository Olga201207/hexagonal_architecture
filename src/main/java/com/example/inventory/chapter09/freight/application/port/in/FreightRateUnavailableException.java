package com.example.inventory.chapter09.freight.application.port.in;

public class FreightRateUnavailableException extends RuntimeException {

    public FreightRateUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
