package com.example.inventory.chapter10.stock.adapter.out.persistence;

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

    @Version
    private long version;

    @Column(name = "warehouse_id", nullable = false, updatable = false, length = 32)
    private String warehouseId;

    @Column(nullable = false, updatable = false, length = 32)
    private String sku;

    @Column(nullable = false)
    private long onHand;

    @Column(nullable = false)
    private long reorderPoint;

    protected StockJpaEntity() {
    }

    void changeOnHand(long onHand) {
        this.onHand = onHand;
    }

    long getOnHand() {
        return onHand;
    }

    long getReorderPoint() {
        return reorderPoint;
    }
}
