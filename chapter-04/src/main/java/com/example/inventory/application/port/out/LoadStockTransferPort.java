package com.example.inventory.application.port.out;

import com.example.inventory.domain.IdempotencyKey;
import com.example.inventory.domain.StockTransfer;
import java.util.Optional;

public interface LoadStockTransferPort {

    Optional<StockTransfer> findByIdempotencyKey(IdempotencyKey idempotencyKey);
}
