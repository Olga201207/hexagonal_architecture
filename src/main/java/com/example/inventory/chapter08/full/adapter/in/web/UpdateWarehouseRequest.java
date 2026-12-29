package com.example.inventory.chapter08.full.adapter.in.web;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.full.application.port.in.UpdateWarehouseCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record UpdateWarehouseRequest(
        @NotBlank(message = "필수입니다.")
        @Size(max = 100, message = "100자 이하여야 합니다.") String name
) {

    UpdateWarehouseCommand toCommand(WarehouseId id) {
        return new UpdateWarehouseCommand(id, name);
    }
}
