package com.example.inventory.chapter04.application.service;

import com.example.inventory.chapter04.application.port.out.LoadStockPort;
import com.example.inventory.chapter04.application.port.out.LoadStockTransferPort;
import com.example.inventory.chapter04.application.port.out.SaveStockPort;
import com.example.inventory.chapter04.application.port.out.SaveStockTransferPort;
import com.example.inventory.chapter04.domain.IdempotencyKey;
import com.example.inventory.chapter04.domain.IdempotencyKeyConflictException;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Stock;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.StockTransfer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 아웃고잉 포트의 메모리 페이크. 수량만 보관하고 조회할 때마다 새 객체를 만들기 때문에
 * 서비스가 저장을 빠뜨리면 테스트가 실패한다. 락과 롤백은 흉내 내지 않는다.
 */
class InMemoryInventory
        implements LoadStockPort, SaveStockPort, LoadStockTransferPort, SaveStockTransferPort {

    private final Map<StockId, Quantity> stocks = new HashMap<>();
    private final Map<IdempotencyKey, StockTransfer> transfers = new LinkedHashMap<>();
    private final List<StockId> lockOrder = new ArrayList<>();

    void put(StockId id, long onHand) {
        stocks.put(id, new Quantity(onHand));
    }

    long onHand(StockId id) {
        return stocks.get(id).value();
    }

    List<StockTransfer> transfers() {
        return List.copyOf(transfers.values());
    }

    List<StockId> lockOrder() {
        return List.copyOf(lockOrder);
    }

    @Override
    public Optional<Stock> findById(StockId id) {
        return Optional.ofNullable(stocks.get(id)).map(onHand -> Stock.restore(id, onHand));
    }

    @Override
    public Optional<Stock> findByIdForUpdate(StockId id) {
        lockOrder.add(id);
        return findById(id);
    }

    @Override
    public void save(Stock stock) {
        stocks.put(stock.id(), stock.onHand());
    }

    @Override
    public Optional<StockTransfer> findByIdempotencyKey(IdempotencyKey idempotencyKey) {
        return Optional.ofNullable(transfers.get(idempotencyKey));
    }

    @Override
    public void save(StockTransfer transfer) {
        if (transfers.putIfAbsent(transfer.idempotencyKey(), transfer) != null) {
            throw new IdempotencyKeyConflictException(transfer.idempotencyKey());
        }
    }
}
