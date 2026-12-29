package com.example.inventory.chapter10.replenishment.application.port.out;

import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter10.replenishment.domain.ReplenishmentOrder;
import com.example.inventory.chapter10.replenishment.domain.ReplenishmentOrderId;
import java.util.Optional;

public interface LoadReplenishmentOrderPort {

    Optional<ReplenishmentOrder> findById(ReplenishmentOrderId id);

    Optional<ReplenishmentOrder> findOpenByStockId(StockId stockId);
}
