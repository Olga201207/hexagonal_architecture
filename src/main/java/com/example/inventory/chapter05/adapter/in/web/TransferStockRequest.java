package com.example.inventory.chapter05.adapter.in.web;

import com.example.inventory.chapter04.application.port.in.TransferStockCommand;
import com.example.inventory.chapter04.domain.IdempotencyKey;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.WarehouseId;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

/** quantity는 래퍼 타입이다. 원시 타입이면 빠진 값과 0을 구분할 수 없다. */
record TransferStockRequest(
        @NotNull(message = "필수입니다.")
        @Pattern(regexp = InputFormat.CODE, message = InputFormat.CODE_MESSAGE) String fromWarehouseId,

        @NotNull(message = "필수입니다.")
        @Pattern(regexp = InputFormat.CODE, message = InputFormat.CODE_MESSAGE) String toWarehouseId,

        @NotNull(message = "필수입니다.")
        @Pattern(regexp = InputFormat.CODE, message = InputFormat.CODE_MESSAGE) String sku,

        @NotNull(message = "필수입니다.")
        @Positive(message = "1 이상이어야 합니다.") Long quantity
) {

    TransferStockCommand toCommand(String idempotencyKey) {
        return new TransferStockCommand(
                new IdempotencyKey(idempotencyKey),
                new Sku(sku),
                new WarehouseId(fromWarehouseId),
                new WarehouseId(toWarehouseId),
                new Quantity(quantity));
    }
}
