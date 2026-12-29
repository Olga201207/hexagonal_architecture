package com.example.inventory.chapter02.application.port.in;

import com.example.inventory.chapter04.application.port.in.InvalidCommandException;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.WarehouseId;
import java.util.Objects;

/** @param days 앞으로 며칠 동안의 수요를 채울지 */
public record AdviseReorderCommand(WarehouseId warehouseId, Sku sku, Quantity onHand, int days) {

    private static final int MAX_DAYS = 90;

    public AdviseReorderCommand {
        Objects.requireNonNull(warehouseId, "warehouseId");
        Objects.requireNonNull(sku, "sku");
        Objects.requireNonNull(onHand, "onHand");
        if (days < 1 || days > MAX_DAYS) {
            throw new InvalidCommandException("예측 기간은 1~%d일이어야 합니다: %d".formatted(MAX_DAYS, days));
        }
    }
}
