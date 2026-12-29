package com.example.inventory.chapter11.adjustmentreason.withservice.adapter.out.persistence;

import com.example.inventory.chapter11.adjustmentreason.withservice.domain.AdjustmentReason;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity(name = "withserviceAdjustmentReason")
@Table(name = "adjustment_reason")
class AdjustmentReasonJpaEntity {

    @Id
    @Column(length = 32)
    private String code;

    @Column(nullable = false, length = 50)
    private String label;

    protected AdjustmentReasonJpaEntity() {
    }

    AdjustmentReasonJpaEntity(AdjustmentReason reason) {
        this.code = reason.code();
        this.label = reason.label();
    }

    AdjustmentReason toDomain() {
        return new AdjustmentReason(code, label);
    }
}
