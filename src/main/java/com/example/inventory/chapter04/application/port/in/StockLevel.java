package com.example.inventory.chapter04.application.port.in;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.StockId;

public record StockLevel(StockId stockId, Quantity onHand) {
}
