package com.example.inventory.chapter08.nomapping.adapter.in.web;

import com.example.inventory.chapter08.nomapping.domain.WarehouseProfile;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record UpdateWarehouseRequest(
        @NotBlank(message = "필수입니다.")
        @Size(max = 100, message = "100자 이하여야 합니다.") String name
) {

    WarehouseProfile toProfile() {
        return new WarehouseProfile(name);
    }
}
