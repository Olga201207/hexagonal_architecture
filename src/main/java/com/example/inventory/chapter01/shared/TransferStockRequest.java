package com.example.inventory.chapter01.shared;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record TransferStockRequest(
        @NotBlank String fromWarehouseId,
        @NotBlank String toWarehouseId,
        @NotBlank String sku,
        @Positive long quantity) {

    @AssertTrue(message = "출발 창고와 도착 창고가 달라야 합니다.")
    boolean isBetweenDifferentWarehouses() {
        return fromWarehouseId == null || !fromWarehouseId.equals(toWarehouseId);
    }
}
