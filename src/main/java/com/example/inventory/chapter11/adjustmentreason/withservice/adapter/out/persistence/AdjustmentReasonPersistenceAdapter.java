package com.example.inventory.chapter11.adjustmentreason.withservice.adapter.out.persistence;

import com.example.inventory.chapter11.adjustmentreason.withservice.application.port.in.ManageAdjustmentReasonsUseCase;
import com.example.inventory.chapter11.adjustmentreason.withservice.domain.AdjustmentReason;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

/** 의도한 지름길: 서비스 없이 영속성 어댑터가 인커밍 포트를 구현한다. 이유와 그만둘 조건은 docs/adr/0003에 있다. */
@Component
class AdjustmentReasonPersistenceAdapter implements ManageAdjustmentReasonsUseCase {

    private final AdjustmentReasonJpaRepository repository;

    AdjustmentReasonPersistenceAdapter(AdjustmentReasonJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<AdjustmentReason> findAll() {
        return repository.findAll(Sort.by("code")).stream().map(AdjustmentReasonJpaEntity::toDomain).toList();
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
