package com.example.inventory.chapter01.shared;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record WriteOffStockRequest(@NotBlank String warehouseId, @NotBlank String sku, @Positive long quantity) {
}
