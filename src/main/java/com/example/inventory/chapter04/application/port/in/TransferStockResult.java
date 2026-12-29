package com.example.inventory.chapter04.application.port.in;

import com.example.inventory.chapter04.domain.StockTransferId;
import java.time.Instant;

public record TransferStockResult(StockTransferId transferId, Instant transferredAt) {
}
