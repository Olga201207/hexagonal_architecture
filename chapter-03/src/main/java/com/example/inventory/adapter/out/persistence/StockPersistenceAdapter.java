package com.example.inventory.adapter.out.persistence;

import com.example.inventory.application.port.out.LoadStockPort;
import com.example.inventory.application.port.out.SaveStockPort;
import com.example.inventory.domain.Quantity;
import com.example.inventory.domain.Sku;
import com.example.inventory.domain.Stock;
import com.example.inventory.domain.WarehouseId;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class StockPersistenceAdapter implements LoadStockPort, SaveStockPort {

    private final SpringDataStockRepository repository;

    StockPersistenceAdapter(SpringDataStockRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Stock> load(WarehouseId warehouseId, Sku sku) {
        return repository.findByWarehouseIdAndSku(warehouseId.value(), sku.value())
                .map(StockPersistenceAdapter::toDomain);
    }

    @Override
    public void save(Stock stock) {
        long warehouseId = stock.warehouseId().value();
        String sku = stock.sku().value();
        StockJpaEntity entity = repository.findByWarehouseIdAndSku(warehouseId, sku)
                .orElseGet(() -> new StockJpaEntity(warehouseId, sku));
        entity.setOnHand(stock.onHand().value());
        repository.save(entity);
    }

    private static Stock toDomain(StockJpaEntity entity) {
        return new Stock(
                new WarehouseId(entity.getWarehouseId()),
                new Sku(entity.getSku()),
                new Quantity(entity.getOnHand()));
    }
}
