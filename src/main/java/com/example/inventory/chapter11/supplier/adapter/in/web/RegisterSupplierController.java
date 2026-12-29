package com.example.inventory.chapter11.supplier.adapter.in.web;

import com.example.inventory.chapter11.supplier.application.RegisterSupplierService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class RegisterSupplierController {

    private final RegisterSupplierService registerSupplierService;

    RegisterSupplierController(RegisterSupplierService registerSupplierService) {
        this.registerSupplierService = registerSupplierService;
    }

    @PostMapping("/suppliers")
    @ResponseStatus(HttpStatus.CREATED)
    void register(@Valid @RequestBody RegisterSupplierRequest request) {
        registerSupplierService.register(request.toCommand());
    }
}
