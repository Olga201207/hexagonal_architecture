package com.example.inventory.chapter09.freight.application.port.in;

import com.example.inventory.chapter04.application.port.in.InvalidCommandException;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.WarehouseId;
import java.util.Objects;

public record QuoteFreightCommand(WarehouseId from, WarehouseId to, Quantity quantity) {

    public QuoteFreightCommand {
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        Objects.requireNonNull(quantity, "quantity");
        if (quantity.isZero()) {
            throw new InvalidCommandException("견적 수량은 1 이상이어야 합니다");
        }
        if (from.equals(to)) {
            throw new InvalidCommandException("출고 창고와 입고 창고가 같을 수 없습니다: " + from.value());
        }
    }
}
