package com.example.inventory.chapter08.nomapping.adapter.in.web;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.nomapping.application.port.in.UpdateWarehouseUseCase;
import com.example.inventory.chapter08.nomapping.application.port.in.WarehouseView;
import com.example.inventory.chapter08.shared.WarehouseCodeFormat;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class UpdateWarehouseController {

    private final UpdateWarehouseUseCase updateWarehouse;

    UpdateWarehouseController(UpdateWarehouseUseCase updateWarehouse) {
        this.updateWarehouse = updateWarehouse;
    }

    @PutMapping("/nomapping/warehouses/{code}")
    WarehouseView update(
            @PathVariable("code")
            @Pattern(regexp = WarehouseCodeFormat.REGEXP, message = WarehouseCodeFormat.MESSAGE)
            String code,
            @Valid @RequestBody UpdateWarehouseRequest request
    ) {
        return updateWarehouse.update(new WarehouseId(code), request.toProfile());
    }
}
