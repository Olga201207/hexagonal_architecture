package com.example.inventory.chapter01.improved.web;

import com.example.inventory.chapter01.improved.service.TransferStockService;
import com.example.inventory.chapter01.shared.TransferStockRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class TransferStockController {

    private final TransferStockService transferStockService;

    TransferStockController(TransferStockService transferStockService) {
        this.transferStockService = transferStockService;
    }

    @PostMapping("/improved/stock-transfers")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void transfer(@Valid @RequestBody TransferStockRequest request) {
        transferStockService.transfer(
                request.fromWarehouseId(), request.toWarehouseId(), request.sku(), request.quantity());
    }
}
