package com.example.inventory.chapter11.supplier.adapter.in.web;

import com.example.inventory.chapter11.supplier.application.UpdateSupplierService;
import com.example.inventory.chapter11.supplier.domain.SupplierCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class UpdateSupplierController {

    private final UpdateSupplierService updateSupplierService;

    UpdateSupplierController(UpdateSupplierService updateSupplierService) {
        this.updateSupplierService = updateSupplierService;
    }

    @PutMapping("/suppliers/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void update(
            @PathVariable("code")
            @Pattern(regexp = SupplierCode.REGEXP, message = "영문 대문자, 숫자, 하이픈으로 1~32자여야 합니다.")
            String code,
            @Valid @RequestBody UpdateSupplierRequest request
    ) {
        updateSupplierService.update(request.toCommand(code));
    }
}
