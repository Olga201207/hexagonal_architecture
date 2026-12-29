package com.example.inventory.chapter10.replenishment.domain;

import java.util.Objects;
import java.util.UUID;

public record ReplenishmentOrderId(UUID value) {

    public ReplenishmentOrderId {
        Objects.requireNonNull(value, "value");
    }

    public static ReplenishmentOrderId newId() {
        return new ReplenishmentOrderId(UUID.randomUUID());
    }
}
