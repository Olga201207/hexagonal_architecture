package com.example.inventory.chapter11.adjustmentreason.withservice.application.port.out;

import com.example.inventory.chapter11.adjustmentreason.withservice.domain.AdjustmentReason;
import java.util.List;
import java.util.Optional;

public interface AdjustmentReasonStorePort {

    List<AdjustmentReason> findAll();

    Optional<AdjustmentReason> find(String code);

    void save(AdjustmentReason reason);

    void delete(String code);
}
