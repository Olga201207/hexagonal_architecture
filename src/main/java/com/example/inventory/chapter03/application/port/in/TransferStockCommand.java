package com.example.inventory.chapter03.application.port.in;

import com.example.inventory.chapter03.domain.Quantity;
import com.example.inventory.chapter03.domain.Sku;
import com.example.inventory.chapter03.domain.WarehouseId;
import java.util.Objects;

public record TransferStockCommand(Sku sku, WarehouseId from, WarehouseId to, Quantity quantity) {

    public TransferStockCommand {
        Objects.requireNonNull(sku);
        Objects.requireNonNull(from);
        Objects.requireNonNull(to);
        Objects.requireNonNull(quantity);
        if (from.equals(to)) {
            throw new IllegalArgumentException("출발 창고와 도착 창고가 같습니다");
        }
        if (quantity.isZero()) {
            throw new IllegalArgumentException("이동 수량은 1 이상이어야 합니다");
        }
    }
}
