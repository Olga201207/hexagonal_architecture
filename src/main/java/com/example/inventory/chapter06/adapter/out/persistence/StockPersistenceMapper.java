package com.example.inventory.chapter06.adapter.out.persistence;

import com.example.inventory.chapter04.domain.IdempotencyKey;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.Stock;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.StockTransfer;
import com.example.inventory.chapter04.domain.StockTransferId;
import com.example.inventory.chapter04.domain.WarehouseId;
import org.springframework.stereotype.Component;

@Component
class StockPersistenceMapper {

    Stock toDomain(StockJpaEntity entity) {
        return Stock.restore(
                new StockId(new WarehouseId(entity.getWarehouseId()), new Sku(entity.getSku())),
                new Quantity(entity.getOnHand()));
    }

    StockJpaEntity toNewEntity(Stock stock) {
        return new StockJpaEntity(
                stock.id().warehouseId().value(), stock.id().sku().value(), stock.onHand().value());
    }

    StockTransfer toDomain(StockTransferJpaEntity entity) {
        return new StockTransfer(
                new StockTransferId(entity.getId()),
                new IdempotencyKey(entity.getIdempotencyKey()),
                new Sku(entity.getSku()),
                new WarehouseId(entity.getFromWarehouseId()),
                new WarehouseId(entity.getToWarehouseId()),
                new Quantity(entity.getQuantity()),
                entity.getTransferredAt());
    }

    StockTransferJpaEntity toNewEntity(StockTransfer transfer) {
        return new StockTransferJpaEntity(
                transfer.id().value(),
                transfer.idempotencyKey().value(),
                transfer.from().value(),
                transfer.to().value(),
                transfer.sku().value(),
                transfer.quantity().value(),
                transfer.transferredAt());
    }
}
