package com.example.inventory.chapter08.full.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface WarehouseRepository extends JpaRepository<WarehouseJpaEntity, String> {
}
