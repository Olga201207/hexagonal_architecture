package com.example.inventory.chapter08.nomapping.application.port.out;

import com.example.inventory.chapter08.nomapping.domain.Warehouse;
import java.util.Optional;

public interface LoadWarehousePort {

    /** 트랜잭션 안에서 읽은 창고를 바꾸면 커밋할 때 저장된다. */
    Optional<Warehouse> findById(String id);
}
