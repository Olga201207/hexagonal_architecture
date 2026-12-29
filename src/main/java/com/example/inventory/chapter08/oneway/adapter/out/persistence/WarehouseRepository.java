package com.example.inventory.chapter08.oneway.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface WarehouseRepository extends JpaRepository<WarehouseJpaEntity, String> {
}
