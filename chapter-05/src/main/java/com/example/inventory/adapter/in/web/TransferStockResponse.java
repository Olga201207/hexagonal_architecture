package com.example.inventory.adapter.in.web;

import com.example.inventory.application.port.in.TransferStockResult;
import java.time.Instant;
import java.util.UUID;

record TransferStockResponse(UUID transferId, Instant transferredAt) {

    static TransferStockResponse from(TransferStockResult result) {
        return new TransferStockResponse(result.transferId().value(), result.transferredAt());
    }
}
