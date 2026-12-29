package com.example.inventory.chapter07.application.service;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter07.application.port.out.LoadCountedStockPort;
import com.example.inventory.chapter07.application.port.out.SaveCountedStockPort;
import com.example.inventory.chapter07.domain.CountedStock;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 두 포트의 페이크. 실제로 저장하고 읽는 메모리 구현이라 어떤 메서드로 저장해도 같은 상태가 된다.
 * 수량만 보관하고 읽을 때마다 새 객체를 만들므로, 서비스가 저장을 빠뜨리면 테스트가 실패한다.
 */
class InMemoryCountedStocks implements LoadCountedStockPort, SaveCountedStockPort {

    private final Map<StockId, Quantity> stocks = new HashMap<>();

    long onHand(StockId id) {
        return stocks.get(id).value();
    }

    @Override
    public Optional<CountedStock> findByIdForUpdate(StockId id) {
        return Optional.ofNullable(stocks.get(id)).map(onHand -> CountedStock.restore(id, onHand));
    }

    @Override
    public List<CountedStock> findAllByIdForUpdate(List<StockId> ids) {
        return ids.stream().map(this::findByIdForUpdate).flatMap(Optional::stream).toList();
    }

    @Override
    public void save(CountedStock stock) {
        stocks.put(stock.id(), stock.onHand());
    }

    @Override
    public void saveAll(List<CountedStock> stocks) {
        stocks.forEach(this::save);
    }
}
