package com.example.inventory.chapter03.adapter.in.web;

import com.example.inventory.chapter03.application.port.in.TransferStockCommand;
import com.example.inventory.chapter03.application.port.in.TransferStockUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class TransferStockController {

    private final TransferStockUseCase transferStockUseCase;

    TransferStockController(TransferStockUseCase transferStockUseCase) {
        this.transferStockUseCase = transferStockUseCase;
    }

    @PostMapping("/api/stock-transfers")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void transfer(@RequestBody TransferStockRequest request) {
        transferStockUseCase.transfer(toCommand(request));
    }

    // 입력 변환에서 난 오류만 400으로 바꾼다. 유스케이스 안의 IllegalArgumentException은 버그이므로 숨기지 않는다.
    private static TransferStockCommand toCommand(TransferStockRequest request) {
        try {
            return request.toCommand();
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage(), e);
        }
    }
}
