package com.example.inventory.chapter08.oneway.domain;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.shared.WarehouseClosedException;
import java.util.List;
import java.util.Objects;

/** 폐쇄된 창고의 정보는 바꿀 수 없다는 규칙을 지킨다. */
public class Warehouse implements WarehouseState {

    private final WarehouseId id;
    private WarehouseProfile profile;
    private final boolean closed;
    private final List<String> zones;

    private Warehouse(WarehouseId id, WarehouseProfile profile, boolean closed, List<String> zones) {
        this.id = Objects.requireNonNull(id, "id");
        this.profile = Objects.requireNonNull(profile, "profile");
        this.closed = closed;
        this.zones = List.copyOf(zones);
    }

    /** 엔티티든 다른 모델이든 상태만 읽어 규칙을 가진 도메인 모델로 만든다. */
    public static Warehouse from(WarehouseState state) {
        return new Warehouse(state.id(), new WarehouseProfile(state.name(), state.alias()), state.closed(), state.zones());
    }

    public void changeProfile(WarehouseProfile profile) {
        if (closed) {
            throw new WarehouseClosedException(id);
        }
        this.profile = Objects.requireNonNull(profile, "profile");
    }

    @Override
    public WarehouseId id() {
        return id;
    }

    @Override
    public String name() {
        return profile.name();
    }

    @Override
    public String alias() {
        return profile.alias();
    }

    @Override
    public boolean closed() {
        return closed;
    }

    @Override
    public List<String> zones() {
        return zones;
    }
}
