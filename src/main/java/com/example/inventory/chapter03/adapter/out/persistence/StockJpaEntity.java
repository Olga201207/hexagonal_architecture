package com.example.inventory.chapter03.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

@Entity
@Table(name = "stock", uniqueConstraints = @UniqueConstraint(columnNames = {"warehouse_id", "sku"}))
class StockJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "warehouse_id", nullable = false, updatable = false)
    private long warehouseId;

    @Column(name = "sku", nullable = false, updatable = false)
    private String sku;

    @Column(name = "on_hand", nullable = false)
    private long onHand;

    // 같은 재고를 동시에 바꾸면 나중에 커밋한 쪽이 실패한다.
    @Version
    private long version;

    protected StockJpaEntity() {
    }

    StockJpaEntity(long warehouseId, String sku) {
        this.warehouseId = warehouseId;
        this.sku = sku;
    }

    long getWarehouseId() {
        return warehouseId;
    }

    String getSku() {
        return sku;
    }

    long getOnHand() {
        return onHand;
    }

    void setOnHand(long onHand) {
        this.onHand = onHand;
    }
}
