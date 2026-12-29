package com.example.inventory.chapter06.adapter.out.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** 목록 조회에서 창고 이름을 붙일 때만 쓴다. */
@Entity
@Table(name = "warehouse")
class WarehouseJpaEntity {

    @Id
    private String id;

    private String name;

    protected WarehouseJpaEntity() {
    }
}
