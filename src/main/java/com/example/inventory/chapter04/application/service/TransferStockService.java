package com.example.inventory.chapter04.application.service;

import com.example.inventory.chapter04.application.port.in.TransferStockCommand;
import com.example.inventory.chapter04.application.port.in.TransferStockResult;
import com.example.inventory.chapter04.application.port.in.TransferStockUseCase;
import com.example.inventory.chapter04.application.port.out.LoadStockPort;
import com.example.inventory.chapter04.application.port.out.LoadStockTransferPort;
import com.example.inventory.chapter04.application.port.out.SaveStockPort;
import com.example.inventory.chapter04.application.port.out.SaveStockTransferPort;
import com.example.inventory.chapter04.domain.Stock;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.StockNotFoundException;
import com.example.inventory.chapter04.domain.StockTransfer;
import com.example.inventory.chapter04.domain.StockTransferId;
import java.time.Clock;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 순서만 조율한다. 수량 규칙은 {@link Stock}이, 멱등키 재사용 규칙은 {@link StockTransfer}가 판단한다. */
@Service
class TransferStockService implements TransferStockUseCase {

    private final LoadStockPort loadStockPort;
    private final SaveStockPort saveStockPort;
    private final LoadStockTransferPort loadStockTransferPort;
    private final SaveStockTransferPort saveStockTransferPort;
    private final Clock clock;

    TransferStockService(
            LoadStockPort loadStockPort,
            SaveStockPort saveStockPort,
            LoadStockTransferPort loadStockTransferPort,
            SaveStockTransferPort saveStockTransferPort,
            Clock clock) {
        this.loadStockPort = loadStockPort;
        this.saveStockPort = saveStockPort;
        this.loadStockTransferPort = loadStockTransferPort;
        this.saveStockTransferPort = saveStockTransferPort;
        this.clock = clock;
    }

    @Override
    @Transactional
    public TransferStockResult transfer(TransferStockCommand command) {
        LockedStocks stocks = lockInOrder(
                new StockId(command.from(), command.sku()),
                new StockId(command.to(), command.sku()));

        // 락을 잡은 뒤에 확인해야, 동시에 들어온 같은 요청이 앞 요청의 기록을 볼 수 있다.
        Optional<StockTransfer> previous =
                loadStockTransferPort.findByIdempotencyKey(command.idempotencyKey());
        if (previous.isPresent()) {
            previous.get().ensureSameRequest(
                    command.sku(), command.from(), command.to(), command.quantity());
            return toResult(previous.get());
        }

        stocks.source().ship(command.quantity());
        stocks.destination().receive(command.quantity());

        StockTransfer transfer = new StockTransfer(
                StockTransferId.generate(),
                command.idempotencyKey(),
                command.sku(),
                command.from(),
                command.to(),
                command.quantity(),
                clock.instant());

        saveStockPort.save(stocks.source());
        saveStockPort.save(stocks.destination());
        saveStockTransferPort.save(transfer);
        return toResult(transfer);
    }

    /** 이동 방향과 무관하게 항상 식별자 순서로 잠가, 서로 반대 방향인 두 이동의 교착을 막는다. */
    private LockedStocks lockInOrder(StockId sourceId, StockId destinationId) {
        if (sourceId.compareTo(destinationId) < 0) {
            Stock source = lock(sourceId);
            Stock destination = lock(destinationId);
            return new LockedStocks(source, destination);
        }
        Stock destination = lock(destinationId);
        Stock source = lock(sourceId);
        return new LockedStocks(source, destination);
    }

    private Stock lock(StockId id) {
        return loadStockPort.findByIdForUpdate(id).orElseThrow(() -> new StockNotFoundException(id));
    }

    private static TransferStockResult toResult(StockTransfer transfer) {
        return new TransferStockResult(transfer.id(), transfer.transferredAt());
    }

    private record LockedStocks(Stock source, Stock destination) {
    }
}
