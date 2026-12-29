package com.example.inventory.chapter01.layered.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

/** 테이블을 그대로 옮긴 모델. 규칙이 없고, 누구나 setter로 어떤 수량이든 넣을 수 있다. */
@Entity
@Table(name = "layered_stock", uniqueConstraints = @UniqueConstraint(columnNames = {"warehouse_id", "sku"}))
public class StockEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "warehouse_id", nullable = false, updatable = false)
    private String warehouseId;

    @Column(nullable = false, updatable = false)
    private String sku;

    @Column(name = "on_hand", nullable = false)
    private long onHand;

    @Version
    private long version;

    protected StockEntity() {
    }

    public StockEntity(String warehouseId, String sku, long onHand) {
        this.warehouseId = warehouseId;
        this.sku = sku;
        this.onHand = onHand;
    }

    public String getWarehouseId() {
        return warehouseId;
    }

    public String getSku() {
        return sku;
    }

    public long getOnHand() {
        return onHand;
    }

    public void setOnHand(long onHand) {
        this.onHand = onHand;
    }
}
