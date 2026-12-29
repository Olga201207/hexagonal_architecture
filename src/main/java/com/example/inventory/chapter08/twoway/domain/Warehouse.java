package com.example.inventory.chapter08.twoway.domain;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.shared.WarehouseClosedException;
import java.util.List;
import java.util.Objects;

/** 폐쇄된 창고의 정보는 바꿀 수 없다는 규칙을 지킨다. */
public class Warehouse {

    private final WarehouseId id;
    private WarehouseProfile profile;
    private final boolean closed;
    private final List<String> zones;

    public Warehouse(WarehouseId id, WarehouseProfile profile, boolean closed, List<String> zones) {
        this.id = Objects.requireNonNull(id, "id");
        this.profile = Objects.requireNonNull(profile, "profile");
        this.closed = closed;
        this.zones = List.copyOf(zones);
    }

    public void changeProfile(WarehouseProfile profile) {
        if (closed) {
            throw new WarehouseClosedException(id);
        }
        this.profile = Objects.requireNonNull(profile, "profile");
    }

    public WarehouseId id() {
        return id;
    }

    public WarehouseProfile profile() {
        return profile;
    }

    public boolean closed() {
        return closed;
    }

    public List<String> zones() {
        return zones;
    }
}
