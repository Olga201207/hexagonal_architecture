package com.example.inventory.chapter06.adapter.out.persistence;

import com.example.inventory.chapter04.application.port.out.LoadStockPort;
import com.example.inventory.chapter06.application.port.out.LoadStockSummariesPort;
import com.example.inventory.chapter04.application.port.out.SaveStockPort;
import com.example.inventory.chapter06.application.port.out.StockSummary;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Stock;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.WarehouseId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Component;

@Component
class StockPersistenceAdapter implements LoadStockPort, SaveStockPort, LoadStockSummariesPort {

    private final StockRepository stockRepository;
    private final StockPersistenceMapper mapper;

    StockPersistenceAdapter(StockRepository stockRepository, StockPersistenceMapper mapper) {
        this.stockRepository = stockRepository;
        this.mapper = mapper;
    }

    /**
     * 엔티티가 아니라 수량만 읽는다. 엔티티로 읽으면 영속성 컨텍스트에 남아서,
     * 뒤이은 잠금 조회가 최신 행 대신 잠그기 전의 엔티티를 돌려준다.
     */
    @Override
    public Optional<Stock> findById(StockId id) {
        return stockRepository.findOnHand(id.warehouseId().value(), id.sku().value())
                .map(onHand -> Stock.restore(id, new Quantity(onHand)));
    }

    @Override
    public Optional<Stock> findByIdForUpdate(StockId id) {
        return findEntityForUpdate(id).map(mapper::toDomain);
    }

    /** 서비스가 이미 잠근 행이면 관리 중인 엔티티의 값만 바꾼다. UPDATE는 플러시할 때 변경 감지가 보낸다. */
    @Override
    public void save(Stock stock) {
        findEntityForUpdate(stock.id()).ifPresentOrElse(
                entity -> entity.changeOnHand(stock.onHand().value()),
                () -> stockRepository.save(mapper.toNewEntity(stock)));
    }

    @Override
    public List<StockSummary> loadSummaries(WarehouseId warehouseId, String afterSku, int limit) {
        return stockRepository.findSummaries(warehouseId.value(), afterSku, Limit.of(limit));
    }

    private Optional<StockJpaEntity> findEntityForUpdate(StockId id) {
        return stockRepository.findForUpdate(id.warehouseId().value(), id.sku().value());
    }
}
