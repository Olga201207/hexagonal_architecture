package com.example.inventory.chapter08.oneway.domain;

import com.example.inventory.chapter04.domain.WarehouseId;
import java.util.List;

/** 도메인 모델과 JPA 엔티티가 함께 구현하는 읽기 전용 상태. 바꾸는 메서드는 두지 않는다. */
public interface WarehouseState {

    WarehouseId id();

    String name();

    String alias();

    boolean closed();

    List<String> zones();
}
