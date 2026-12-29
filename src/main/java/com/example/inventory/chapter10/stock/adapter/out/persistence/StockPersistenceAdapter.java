package com.example.inventory.chapter10.stock.adapter.out.persistence;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.StockNotFoundException;
import com.example.inventory.chapter10.stock.application.port.out.LoadStockPort;
import com.example.inventory.chapter10.stock.application.port.out.SaveStockPort;
import com.example.inventory.chapter10.stock.domain.Stock;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class StockPersistenceAdapter implements LoadStockPort, SaveStockPort {

    private final StockRepository repository;

    StockPersistenceAdapter(StockRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Stock> findById(StockId id) {
        return findEntity(id).map(entity -> Stock.restore(
                id, new Quantity(entity.getOnHand()), new Quantity(entity.getReorderPoint())));
    }

    /** 같은 트랜잭션에서 읽은 엔티티의 값만 바꾼다. 그사이 다른 요청이 먼저 바꿨으면 @Version이 실패시킨다. */
    @Override
    public void save(Stock stock) {
        findEntity(stock.id())
                .orElseThrow(() -> new StockNotFoundException(stock.id()))
                .changeOnHand(stock.onHand().value());
    }

    private Optional<StockJpaEntity> findEntity(StockId id) {
        return repository.findByWarehouseIdAndSku(id.warehouseId().value(), id.sku().value());
    }
}
