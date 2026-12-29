package com.example.inventory.domain;

import java.util.Objects;
import java.util.UUID;

public record StockTransferId(UUID value) {

    public StockTransferId {
        Objects.requireNonNull(value, "value");
    }

    public static StockTransferId generate() {
        return new StockTransferId(UUID.randomUUID());
    }
}
