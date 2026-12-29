package com.example.inventory.chapter06.adapter.out.persistence;

import com.example.inventory.chapter04.application.port.out.LoadStockTransferPort;
import com.example.inventory.chapter04.application.port.out.SaveStockTransferPort;
import com.example.inventory.chapter04.domain.IdempotencyKey;
import com.example.inventory.chapter04.domain.IdempotencyKeyConflictException;
import com.example.inventory.chapter04.domain.StockTransfer;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
class StockTransferPersistenceAdapter implements LoadStockTransferPort, SaveStockTransferPort {

    private static final String IDEMPOTENCY_KEY_CONSTRAINT = "uk_stock_transfer_idempotency_key";

    private final StockTransferRepository transferRepository;
    private final StockPersistenceMapper mapper;

    StockTransferPersistenceAdapter(StockTransferRepository transferRepository, StockPersistenceMapper mapper) {
        this.transferRepository = transferRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<StockTransfer> findByIdempotencyKey(IdempotencyKey idempotencyKey) {
        return transferRepository.findByIdempotencyKey(idempotencyKey.value()).map(mapper::toDomain);
    }

    @Override
    public void save(StockTransfer transfer) {
        try {
            // 커밋까지 미루지 않고 여기서 INSERT해야 제약 위반을 도메인 예외로 바꿀 수 있다.
            transferRepository.saveAndFlush(mapper.toNewEntity(transfer));
        } catch (DataIntegrityViolationException e) {
            if (!isIdempotencyKeyViolation(e)) {
                throw e;
            }
            IdempotencyKeyConflictException conflict =
                    new IdempotencyKeyConflictException(transfer.idempotencyKey());
            conflict.initCause(e);
            throw conflict;
        }
    }

    private static boolean isIdempotencyKeyViolation(DataIntegrityViolationException e) {
        String message = e.getMostSpecificCause().getMessage();
        return message != null && message.contains(IDEMPOTENCY_KEY_CONSTRAINT);
    }
}
