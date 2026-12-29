package com.example.inventory.chapter08.full.adapter.in.web;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.full.application.port.in.UpdateWarehouseCommand;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

record UpdateWarehouseRequest(
        @NotBlank(message = "필수입니다.")
        @Size(max = 100, message = "100자 이하여야 합니다.") String name,

        @Size(max = 30, message = "30자 이하여야 합니다.")
        @Pattern(regexp = ".*\\S.*", message = "공백만 넣을 수 없습니다.") String alias
) {

    UpdateWarehouseCommand toCommand(WarehouseId id) {
        return new UpdateWarehouseCommand(id, name, alias);
    }
}
