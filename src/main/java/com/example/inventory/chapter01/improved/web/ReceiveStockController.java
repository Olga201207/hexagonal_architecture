package com.example.inventory.chapter01.improved.web;

import com.example.inventory.chapter01.improved.service.ReceiveStockService;
import com.example.inventory.chapter01.shared.ReceiveStockRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ReceiveStockController {

    private final ReceiveStockService receiveStockService;

    ReceiveStockController(ReceiveStockService receiveStockService) {
        this.receiveStockService = receiveStockService;
    }

    @PostMapping("/improved/stock-receipts")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void receive(@Valid @RequestBody ReceiveStockRequest request) {
        receiveStockService.receive(request.warehouseId(), request.sku(), request.quantity());
    }
}
