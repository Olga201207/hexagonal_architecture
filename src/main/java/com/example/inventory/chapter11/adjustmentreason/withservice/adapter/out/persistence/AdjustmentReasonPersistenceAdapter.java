package com.example.inventory.chapter11.adjustmentreason.withservice.adapter.out.persistence;

import com.example.inventory.chapter11.adjustmentreason.withservice.application.port.out.AdjustmentReasonStorePort;
import com.example.inventory.chapter11.adjustmentreason.withservice.domain.AdjustmentReason;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

@Component
class AdjustmentReasonPersistenceAdapter implements AdjustmentReasonStorePort {

    private final AdjustmentReasonJpaRepository repository;

    AdjustmentReasonPersistenceAdapter(AdjustmentReasonJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<AdjustmentReason> findAll() {
        return repository.findAll(Sort.by("code")).stream().map(AdjustmentReasonJpaEntity::toDomain).toList();
    }

    @Override
    public Optional<AdjustmentReason> find(String code) {
        return repository.findById(code).map(AdjustmentReasonJpaEntity::toDomain);
    }

    @Override
    public void save(AdjustmentReason reason) {
        repository.save(new AdjustmentReasonJpaEntity(reason));
    }

    @Override
    public void delete(String code) {
        repository.deleteById(code);
    }
}
