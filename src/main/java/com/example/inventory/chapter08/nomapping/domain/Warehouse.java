package com.example.inventory.chapter08.nomapping.domain;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.shared.WarehouseClosedException;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 도메인 모델이면서 JPA 엔티티다. 변환 코드가 없는 대신, 기본 생성자와 final이 아닌 필드처럼
 * JPA가 요구하는 모양이 도메인에 들어온다.
 */
@Entity(name = "NoMappingWarehouse")
@Table(name = "warehouse")
public class Warehouse {

    @Id
    private String id;

    @Embedded
    private WarehouseProfile profile;

    private boolean closed;

    /** 기본값이 지연 로딩이다. 트랜잭션 안에서 처음 읽어야 한다. */
    @ElementCollection
    @CollectionTable(name = "warehouse_zone", joinColumns = @JoinColumn(name = "warehouse_id"))
    @Column(name = "zone_code")
    @OrderBy
    private Set<String> zones = new LinkedHashSet<>();

    protected Warehouse() {
    }

    public void changeProfile(WarehouseProfile profile) {
        if (closed) {
            throw new WarehouseClosedException(id());
        }
        this.profile = profile;
    }

    public WarehouseId id() {
        return new WarehouseId(id);
    }

    public WarehouseProfile profile() {
        return profile;
    }

    public boolean closed() {
        return closed;
    }

    public List<String> zones() {
        return List.copyOf(zones);
    }
}
