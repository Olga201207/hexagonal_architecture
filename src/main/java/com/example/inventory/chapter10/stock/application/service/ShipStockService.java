package com.example.inventory.chapter10.stock.application.service;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.StockNotFoundException;
import com.example.inventory.chapter10.stock.application.event.StockRanLow;
import com.example.inventory.chapter10.stock.application.port.in.ShipStockUseCase;
import com.example.inventory.chapter10.stock.application.port.out.LoadStockPort;
import com.example.inventory.chapter10.stock.application.port.out.PublishStockEventPort;
import com.example.inventory.chapter10.stock.application.port.out.SaveStockPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 보충 발주를 직접 부르지 않는다. 직접 부르면 보충 발주도 입고 때 재고를 부르므로 두 기능이 서로 의존한다. */
@Service
class ShipStockService implements ShipStockUseCase {

    private final LoadStockPort loadStockPort;
    private final SaveStockPort saveStockPort;
    private final PublishStockEventPort publishStockEventPort;

    ShipStockService(LoadStockPort loadStockPort, SaveStockPort saveStockPort,
            PublishStockEventPort publishStockEventPort) {
        this.loadStockPort = loadStockPort;
        this.saveStockPort = saveStockPort;
        this.publishStockEventPort = publishStockEventPort;
    }

    @Override
    @Transactional
    public void ship(StockId stockId, Quantity quantity) {
        var stock = loadStockPort.findById(stockId).orElseThrow(() -> new StockNotFoundException(stockId));
        stock.ship(quantity);
        saveStockPort.save(stock);

        if (stock.isLow()) {
            publishStockEventPort.publish(new StockRanLow(stock.id(), stock.onHand(), stock.reorderPoint()));
        }
    }
}
