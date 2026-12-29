package com.example.inventory.chapter06.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 도메인의 복합 식별자(창고, SKU) 대신 대리 키를 쓴다. 이 차이는 어댑터 밖에서 보이지 않는다. */
@Entity
@Table(name = "stock")
class StockJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false, length = 32)
    private String warehouseId;

    @Column(nullable = false, updatable = false, length = 32)
    private String sku;

    @Column(nullable = false)
    private long onHand;

    protected StockJpaEntity() {
    }

    StockJpaEntity(String warehouseId, String sku, long onHand) {
        this.warehouseId = warehouseId;
        this.sku = sku;
        this.onHand = onHand;
    }

    void changeOnHand(long onHand) {
        this.onHand = onHand;
    }

    String getWarehouseId() {
        return warehouseId;
    }

    String getSku() {
        return sku;
    }

    long getOnHand() {
        return onHand;
    }
}
