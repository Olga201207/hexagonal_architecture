package com.example.inventory.chapter10.replenishment.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.util.UUID;

@Entity
@Table(name = "replenishment_order")
class ReplenishmentOrderJpaEntity {

    @Id
    private UUID id;

    /** 식별자를 직접 정하므로, 새 엔티티인지는 이 값이 null인지로 판단한다. */
    @Version
    private Long version;

    @Column(nullable = false, updatable = false, length = 32)
    private String warehouseId;

    @Column(nullable = false, updatable = false, length = 32)
    private String sku;

    @Column(nullable = false, updatable = false)
    private long quantity;

    @Column(nullable = false)
    private boolean received;

    protected ReplenishmentOrderJpaEntity() {
    }

    ReplenishmentOrderJpaEntity(UUID id, String warehouseId, String sku, long quantity, boolean received) {
        this.id = id;
        this.warehouseId = warehouseId;
        this.sku = sku;
        this.quantity = quantity;
        this.received = received;
    }

    void changeReceived(boolean received) {
        this.received = received;
    }

    UUID getId() {
        return id;
    }

    String getWarehouseId() {
        return warehouseId;
    }

    String getSku() {
        return sku;
    }

    long getQuantity() {
        return quantity;
    }

    boolean isReceived() {
        return received;
    }
}
