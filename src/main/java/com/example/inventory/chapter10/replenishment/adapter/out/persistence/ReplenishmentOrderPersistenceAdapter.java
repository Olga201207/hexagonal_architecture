package com.example.inventory.chapter10.replenishment.adapter.out.persistence;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter10.replenishment.application.port.out.LoadReplenishmentOrderPort;
import com.example.inventory.chapter10.replenishment.application.port.out.SaveReplenishmentOrderPort;
import com.example.inventory.chapter10.replenishment.domain.ReplenishmentOrder;
import com.example.inventory.chapter10.replenishment.domain.ReplenishmentOrderId;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class ReplenishmentOrderPersistenceAdapter implements LoadReplenishmentOrderPort, SaveReplenishmentOrderPort {

    private final ReplenishmentOrderRepository repository;

    ReplenishmentOrderPersistenceAdapter(ReplenishmentOrderRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<ReplenishmentOrder> findById(ReplenishmentOrderId id) {
        return repository.findById(id.value()).map(this::toDomain);
    }

    @Override
    public Optional<ReplenishmentOrder> findOpenByStockId(StockId stockId) {
        return repository.findByWarehouseIdAndSkuAndReceivedFalse(
                stockId.warehouseId().value(), stockId.sku().value()).map(this::toDomain);
    }

    @Override
    public void save(ReplenishmentOrder order) {
        repository.findById(order.id().value()).ifPresentOrElse(
                entity -> entity.changeReceived(order.isReceived()),
                () -> repository.save(new ReplenishmentOrderJpaEntity(
                        order.id().value(), order.stockId().warehouseId().value(), order.stockId().sku().value(),
                        order.quantity().value(), order.isReceived())));
    }

    private ReplenishmentOrder toDomain(ReplenishmentOrderJpaEntity entity) {
        return ReplenishmentOrder.restore(
                new ReplenishmentOrderId(entity.getId()),
                new StockId(new WarehouseId(entity.getWarehouseId()), new Sku(entity.getSku())),
                new Quantity(entity.getQuantity()),
                entity.isReceived());
    }
}
