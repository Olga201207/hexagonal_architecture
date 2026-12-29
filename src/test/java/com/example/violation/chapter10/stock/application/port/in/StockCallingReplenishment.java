package com.example.violation.chapter10.stock.application.port.in;

import com.example.violation.chapter10.replenishment.application.port.in.ReplenishmentCallingStock;

/** 이벤트로 끊기 전의 모습. 출고하면서 보충 발주를 직접 부른다. */
public class StockCallingReplenishment {

    private ReplenishmentCallingStock replenishment;

    public void ship() {
        replenishment.request();
    }

    public void receive() {
    }
}
