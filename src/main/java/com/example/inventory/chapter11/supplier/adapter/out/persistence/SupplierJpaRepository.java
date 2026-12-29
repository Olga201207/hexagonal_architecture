package com.example.inventory.chapter11.supplier.adapter.out.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface SupplierJpaRepository extends JpaRepository<SupplierJpaEntity, String> {
}
