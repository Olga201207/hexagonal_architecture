package com.example.inventory.chapter05.adapter.in.web;

import com.example.inventory.chapter04.application.port.in.TransferStockUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class TransferStockController {

    private final TransferStockUseCase transferStockUseCase;

    TransferStockController(TransferStockUseCase transferStockUseCase) {
        this.transferStockUseCase = transferStockUseCase;
    }

    @PostMapping("/stock-transfers")
    @ResponseStatus(HttpStatus.CREATED)
    TransferStockResponse transfer(
            @RequestHeader("Idempotency-Key")
            @Pattern(regexp = InputFormat.IDEMPOTENCY_KEY, message = InputFormat.IDEMPOTENCY_KEY_MESSAGE)
            String idempotencyKey,
            @Valid @RequestBody TransferStockRequest request
    ) {
        return TransferStockResponse.from(transferStockUseCase.transfer(request.toCommand(idempotencyKey)));
    }
}
