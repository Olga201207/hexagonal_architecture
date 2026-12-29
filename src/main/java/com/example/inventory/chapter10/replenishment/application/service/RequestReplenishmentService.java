package com.example.inventory.chapter10.replenishment.application.service;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter10.replenishment.application.port.in.RequestReplenishmentUseCase;
import com.example.inventory.chapter10.replenishment.application.port.out.LoadReplenishmentOrderPort;
import com.example.inventory.chapter10.replenishment.application.port.out.SaveReplenishmentOrderPort;
import com.example.inventory.chapter10.replenishment.domain.ReplenishmentOrder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class RequestReplenishmentService implements RequestReplenishmentUseCase {

    private final LoadReplenishmentOrderPort loadOrderPort;
    private final SaveReplenishmentOrderPort saveOrderPort;

    RequestReplenishmentService(LoadReplenishmentOrderPort loadOrderPort, SaveReplenishmentOrderPort saveOrderPort) {
        this.loadOrderPort = loadOrderPort;
        this.saveOrderPort = saveOrderPort;
    }

    @Override
    @Transactional
    public void request(StockId stockId, Quantity onHand, Quantity reorderPoint) {
        if (loadOrderPort.findOpenByStockId(stockId).isPresent()) {
            return;
        }
        saveOrderPort.save(ReplenishmentOrder.place(stockId, onHand, reorderPoint));
    }
}
