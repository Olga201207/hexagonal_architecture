package com.example.inventory.chapter06.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface StockTransferRepository extends JpaRepository<StockTransferJpaEntity, UUID> {

    Optional<StockTransferJpaEntity> findByIdempotencyKey(String idempotencyKey);
}
