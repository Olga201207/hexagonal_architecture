package com.example.inventory.chapter11.adjustmentreason.withservice.application.service;

import com.example.inventory.chapter11.adjustmentreason.withservice.application.port.in.ManageAdjustmentReasonsUseCase;
import com.example.inventory.chapter11.adjustmentreason.withservice.application.port.out.AdjustmentReasonStorePort;
import com.example.inventory.chapter11.adjustmentreason.withservice.domain.AdjustmentReason;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 지름길을 그만둔 모습. 삭제 규칙이 생겨 컨트롤러와 어댑터 사이에 서비스를 넣었다. */
@Service
@Transactional
class ManageAdjustmentReasonsService implements ManageAdjustmentReasonsUseCase {

    private final AdjustmentReasonStorePort store;

    ManageAdjustmentReasonsService(AdjustmentReasonStorePort store) {
        this.store = store;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdjustmentReason> findAll() {
        return store.findAll();
    }

    @Override
    public void save(AdjustmentReason reason) {
        store.save(reason);
    }

    @Override
    public void delete(String code) {
        store.find(code).ifPresent(reason -> {
            reason.ensureDeletable();
            store.delete(code);
        });
    }
}
