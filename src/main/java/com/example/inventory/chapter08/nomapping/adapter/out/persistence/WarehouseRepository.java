package com.example.inventory.chapter08.nomapping.adapter.out.persistence;

import com.example.inventory.chapter08.nomapping.application.port.out.LoadWarehousePort;
import com.example.inventory.chapter08.nomapping.domain.Warehouse;
import java.util.Optional;
import org.springframework.data.repository.Repository;

/** 변환할 것이 없어 Spring Data 리포지토리가 곧 포트의 구현체다. */
interface WarehouseRepository extends Repository<Warehouse, String>, LoadWarehousePort {

    @Override
    Optional<Warehouse> findById(String id);
}
