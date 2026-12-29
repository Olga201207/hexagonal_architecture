package com.example.inventory.chapter10.replenishment.application.port.out;

import com.example.inventory.chapter10.replenishment.domain.ReplenishmentOrder;

public interface SaveReplenishmentOrderPort {

    void save(ReplenishmentOrder order);
}
