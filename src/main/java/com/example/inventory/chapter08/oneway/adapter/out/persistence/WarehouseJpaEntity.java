package com.example.inventory.chapter08.oneway.adapter.out.persistence;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.oneway.domain.WarehouseState;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** 상태 인터페이스를 직접 구현해 도메인 모델로 바꾸지 않고 밖으로 나간다. */
@Entity(name = "OneWayWarehouse")
@Table(name = "warehouse")
class WarehouseJpaEntity implements WarehouseState {

    @Id
    private String id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 30)
    private String alias;

    private boolean closed;

    /** 기본값이 지연 로딩이다. 트랜잭션 안에서 처음 읽어야 한다. */
    @ElementCollection
    @CollectionTable(name = "warehouse_zone", joinColumns = @JoinColumn(name = "warehouse_id"))
    @Column(name = "zone_code")
    @OrderBy
    private Set<String> zones = new LinkedHashSet<>();

    protected WarehouseJpaEntity() {
    }

    void changeProfile(String name, String alias) {
        this.name = name;
        this.alias = alias;
    }

    @Override
    public WarehouseId id() {
        return new WarehouseId(id);
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public String alias() {
        return alias;
    }

    @Override
    public boolean closed() {
        return closed;
    }

    @Override
    public List<String> zones() {
        return List.copyOf(zones);
    }
}
