package com.example.inventory.chapter01.improved.web;

import com.example.inventory.chapter01.improved.service.WriteOffStockService;
import com.example.inventory.chapter01.shared.WriteOffStockRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class WriteOffStockController {

    private final WriteOffStockService writeOffStockService;

    WriteOffStockController(WriteOffStockService writeOffStockService) {
        this.writeOffStockService = writeOffStockService;
    }

    @PostMapping("/improved/stock-write-offs")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void writeOff(@Valid @RequestBody WriteOffStockRequest request) {
        writeOffStockService.writeOff(request.warehouseId(), request.sku(), request.quantity());
    }
}
