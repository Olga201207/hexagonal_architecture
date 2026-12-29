package com.example.inventory.chapter06.adapter.out.persistence;

import com.example.inventory.chapter06.application.port.out.StockSummary;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

interface StockRepository extends JpaRepository<StockJpaEntity, Long> {

    @Query("select s.onHand from StockJpaEntity s where s.warehouseId = :warehouseId and s.sku = :sku")
    Optional<Long> findOnHand(String warehouseId, String sku);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StockJpaEntity s where s.warehouseId = :warehouseId and s.sku = :sku")
    Optional<StockJpaEntity> findForUpdate(String warehouseId, String sku);

    @Query("""
            select new com.example.inventory.chapter06.application.port.out.StockSummary(w.id, w.name, s.sku, s.onHand)
            from StockJpaEntity s join WarehouseJpaEntity w on w.id = s.warehouseId
            where s.warehouseId = :warehouseId and s.sku > :afterSku
            order by s.sku
            """)
    List<StockSummary> findSummaries(String warehouseId, String afterSku, Limit limit);
}
