package com.example.inventory.chapter08.full.adapter.in.web;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.full.application.port.in.UpdateWarehouseUseCase;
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
    private final UpdateWarehouseResponseMapper responseMapper;

    UpdateWarehouseController(UpdateWarehouseUseCase updateWarehouse, UpdateWarehouseResponseMapper responseMapper) {
        this.updateWarehouse = updateWarehouse;
        this.responseMapper = responseMapper;
    }

    @PutMapping("/full/warehouses/{code}")
    UpdateWarehouseResponse update(
            @PathVariable("code")
            @Pattern(regexp = WarehouseCodeFormat.REGEXP, message = WarehouseCodeFormat.MESSAGE)
            String code,
            @Valid @RequestBody UpdateWarehouseRequest request
    ) {
        return responseMapper.toResponse(updateWarehouse.update(request.toCommand(new WarehouseId(code))));
    }
}
