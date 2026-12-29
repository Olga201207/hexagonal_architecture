package com.example.inventory.chapter06.adapter.out.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.domain.Persistable;

/**
 * ID를 애플리케이션이 정하므로 {@link Persistable}로 새 엔티티임을 알린다.
 * 그러지 않으면 Spring Data의 save가 persist 대신 merge를 골라 INSERT 전에 SELECT를 한 번 더 한다.
 */
@Entity
@Table(name = "stock_transfer")
class StockTransferJpaEntity implements Persistable<UUID> {

    @Id
    @Column(columnDefinition = "binary(16)")
    private UUID id;

    @Column(nullable = false, updatable = false, length = 64)
    private String idempotencyKey;

    @Column(nullable = false, updatable = false)
    private String fromWarehouseId;

    @Column(nullable = false, updatable = false)
    private String toWarehouseId;

    @Column(nullable = false, updatable = false, length = 32)
    private String sku;

    @Column(nullable = false, updatable = false)
    private long quantity;

    @Column(nullable = false, updatable = false)
    private Instant transferredAt;

    @Transient
    private boolean isNew = true;

    protected StockTransferJpaEntity() {
    }

    StockTransferJpaEntity(UUID id, String idempotencyKey, String fromWarehouseId, String toWarehouseId,
            String sku, long quantity, Instant transferredAt) {
        this.id = id;
        this.idempotencyKey = idempotencyKey;
        this.fromWarehouseId = fromWarehouseId;
        this.toWarehouseId = toWarehouseId;
        this.sku = sku;
        this.quantity = quantity;
        this.transferredAt = transferredAt;
    }

    @PostLoad
    @PostPersist
    void markNotNew() {
        isNew = false;
    }

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    String getIdempotencyKey() {
        return idempotencyKey;
    }

    String getFromWarehouseId() {
        return fromWarehouseId;
    }

    String getToWarehouseId() {
        return toWarehouseId;
    }

    String getSku() {
        return sku;
    }

    long getQuantity() {
        return quantity;
    }

    Instant getTransferredAt() {
        return transferredAt;
    }
}
