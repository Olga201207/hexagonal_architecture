package com.example.inventory.chapter05.adapter.in.web;

import com.example.inventory.chapter04.application.port.in.TransferStockResult;
import java.time.Instant;
import java.util.UUID;

record TransferStockResponse(UUID transferId, Instant transferredAt) {

    static TransferStockResponse from(TransferStockResult result) {
        return new TransferStockResponse(result.transferId().value(), result.transferredAt());
    }
}
