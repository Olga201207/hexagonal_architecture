package com.example.inventory.application.port.in;

import com.example.inventory.domain.Quantity;
import com.example.inventory.domain.StockId;

public record StockLevel(StockId stockId, Quantity onHand) {
}
