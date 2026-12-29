package com.example.inventory.chapter03.domain;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(WarehouseId warehouseId, Sku sku, Quantity onHand, Quantity requested) {
        super("창고 %d의 %s 재고가 부족합니다: 보유 %d, 요청 %d"
                .formatted(warehouseId.value(), sku.value(), onHand.value(), requested.value()));
    }
}
