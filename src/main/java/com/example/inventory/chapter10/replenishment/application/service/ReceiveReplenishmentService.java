package com.example.inventory.chapter10.replenishment.application.service;

import com.example.inventory.chapter10.replenishment.application.port.in.ReceiveReplenishmentUseCase;
import com.example.inventory.chapter10.replenishment.application.port.out.LoadReplenishmentOrderPort;
import com.example.inventory.chapter10.replenishment.application.port.out.SaveReplenishmentOrderPort;
import com.example.inventory.chapter10.replenishment.domain.ReplenishmentNotFoundException;
import com.example.inventory.chapter10.replenishment.domain.ReplenishmentOrderId;
import com.example.inventory.chapter10.stock.application.port.in.ReceiveStockUseCase;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 재고 기능은 공개된 인커밍 포트로만 부른다. 의존은 보충 발주에서 재고로 향하는 한 방향뿐이다. */
@Service
class ReceiveReplenishmentService implements ReceiveReplenishmentUseCase {

    private final LoadReplenishmentOrderPort loadOrderPort;
    private final SaveReplenishmentOrderPort saveOrderPort;
    private final ReceiveStockUseCase receiveStockUseCase;

    ReceiveReplenishmentService(LoadReplenishmentOrderPort loadOrderPort, SaveReplenishmentOrderPort saveOrderPort,
            ReceiveStockUseCase receiveStockUseCase) {
        this.loadOrderPort = loadOrderPort;
        this.saveOrderPort = saveOrderPort;
        this.receiveStockUseCase = receiveStockUseCase;
    }

    @Override
    @Transactional
    public void receive(ReplenishmentOrderId orderId) {
        var order = loadOrderPort.findById(orderId)
                .orElseThrow(() -> new ReplenishmentNotFoundException(orderId));
        order.receive();
        saveOrderPort.save(order);
        receiveStockUseCase.receive(order.stockId(), order.quantity());
    }
}
