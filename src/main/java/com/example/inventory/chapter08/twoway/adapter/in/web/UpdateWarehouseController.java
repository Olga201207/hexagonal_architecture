package com.example.inventory.chapter08.twoway.adapter.in.web;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.shared.WarehouseCodeFormat;
import com.example.inventory.chapter08.twoway.application.port.in.UpdateWarehouseUseCase;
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

    @PutMapping("/twoway/warehouses/{code}")
    WarehouseResponse update(
            @PathVariable("code")
            @Pattern(regexp = WarehouseCodeFormat.REGEXP, message = WarehouseCodeFormat.MESSAGE)
            String code,
            @Valid @RequestBody UpdateWarehouseRequest request
    ) {
        return WarehouseResponse.from(updateWarehouse.update(new WarehouseId(code), request.toProfile()));
    }
}
