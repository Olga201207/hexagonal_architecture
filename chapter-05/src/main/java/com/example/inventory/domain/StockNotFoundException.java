package com.example.inventory.domain;

public class StockNotFoundException extends InventoryException {

    public StockNotFoundException(WarehouseId warehouseId, Sku sku) {
        super("창고 %s에 %s 재고가 없습니다.".formatted(warehouseId.value(), sku.value()));
    }
}
