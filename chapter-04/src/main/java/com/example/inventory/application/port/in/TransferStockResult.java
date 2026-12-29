package com.example.inventory.application.port.in;

import com.example.inventory.domain.StockTransferId;
import java.time.Instant;

public record TransferStockResult(StockTransferId transferId, Instant transferredAt) {
}
