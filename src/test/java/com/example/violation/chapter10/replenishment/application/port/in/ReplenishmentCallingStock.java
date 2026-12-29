package com.example.violation.chapter10.replenishment.application.port.in;

import com.example.violation.chapter10.stock.application.port.in.StockCallingReplenishment;

/** 입고하면서 재고를 부른다. 재고도 이 클래스를 부르므로 두 기능이 서로 의존한다. */
public class ReplenishmentCallingStock {

    private StockCallingReplenishment stock;

    public void request() {
    }

    public void receive() {
        stock.receive();
    }
}
