package com.example.inventory.chapter10.replenishment.application.port.in;

import com.example.inventory.chapter10.replenishment.domain.ReplenishmentOrderId;

public interface ReceiveReplenishmentUseCase {

    /** 발주한 물건이 도착했다. 발주를 닫고 재고를 늘린다. */
    void receive(ReplenishmentOrderId orderId);
}
