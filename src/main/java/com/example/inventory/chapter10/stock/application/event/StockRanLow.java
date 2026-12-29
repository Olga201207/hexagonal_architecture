package com.example.inventory.chapter10.stock.application.event;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.StockId;

/** 출고 뒤 재고가 재주문점 이하가 되었다. 다른 기능에 공개하는 약속이므로 이 기능의 도메인 모델은 담지 않는다. */
public record StockRanLow(StockId stockId, Quantity onHand, Quantity reorderPoint) {
}
