package com.example.inventory.chapter10.stock.adapter.out.event;

import com.example.inventory.chapter10.stock.application.event.StockRanLow;
import com.example.inventory.chapter10.stock.application.port.out.PublishStockEventPort;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
class SpringStockEventPublisher implements PublishStockEventPort {

    private final ApplicationEventPublisher publisher;

    SpringStockEventPublisher(ApplicationEventPublisher publisher) {
        this.publisher = publisher;
    }

    @Override
    public void publish(StockRanLow event) {
        publisher.publishEvent(event);
    }
}
