package com.example.inventory.chapter04.application.port.out;

import com.example.inventory.chapter04.domain.IdempotencyKey;
import com.example.inventory.chapter04.domain.StockTransfer;
import java.util.Optional;

public interface LoadStockTransferPort {

    Optional<StockTransfer> findByIdempotencyKey(IdempotencyKey idempotencyKey);
}
