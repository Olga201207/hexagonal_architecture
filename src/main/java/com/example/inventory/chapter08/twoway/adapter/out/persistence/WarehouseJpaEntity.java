package com.example.inventory.chapter08.twoway.adapter.out.persistence;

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

@Entity(name = "TwoWayWarehouse")
@Table(name = "warehouse")
class WarehouseJpaEntity {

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

    String getId() {
        return id;
    }

    String getName() {
        return name;
    }

    String getAlias() {
        return alias;
    }

    boolean isClosed() {
        return closed;
    }

    List<String> getZones() {
        return List.copyOf(zones);
    }
}
