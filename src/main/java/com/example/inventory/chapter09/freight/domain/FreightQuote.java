package com.example.inventory.chapter09.freight.domain;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.WarehouseId;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** 재고를 옮기기 전에 받아 둔 운임 견적. 나중에 요율이 바뀌어도 견적의 금액은 그대로다. */
public record FreightQuote(
        UUID id,
        WarehouseId from,
        WarehouseId to,
        Quantity quantity,
        FreightRate rate,
        Instant quotedAt) {

    public FreightQuote {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        Objects.requireNonNull(quantity, "quantity");
        Objects.requireNonNull(rate, "rate");
        Objects.requireNonNull(quotedAt, "quotedAt");
    }

    public long totalWon() {
        return rate.costOf(quantity);
    }
}
