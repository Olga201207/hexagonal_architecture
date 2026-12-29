package com.example.inventory.chapter11.supplier.adapter.out.persistence;

import com.example.inventory.chapter11.supplier.application.port.out.LoadSupplierPort;
import com.example.inventory.chapter11.supplier.application.port.out.SaveSupplierPort;
import com.example.inventory.chapter11.supplier.domain.DuplicateSupplierException;
import com.example.inventory.chapter11.supplier.domain.Supplier;
import com.example.inventory.chapter11.supplier.domain.SupplierCode;
import com.example.inventory.chapter11.supplier.domain.SupplierNotFoundException;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
class SupplierPersistenceAdapter implements LoadSupplierPort, SaveSupplierPort {

    private final SupplierJpaRepository repository;

    SupplierPersistenceAdapter(SupplierJpaRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Supplier> load(SupplierCode code) {
        return repository.findById(code.value()).map(SupplierJpaEntity::toDomain);
    }

    /**
     * 먼저 조회하지 않고 기본 키에 맡긴다. 같은 코드가 동시에 들어와도 하나만 등록된다.
     * 필수 값과 길이는 도메인이 먼저 막으므로 여기서 나는 제약 위반은 코드 중복뿐이다.
     */
    @Override
    public void add(Supplier supplier) {
        try {
            repository.saveAndFlush(new SupplierJpaEntity(supplier));
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateSupplierException(supplier.code());
        }
    }

    @Override
    public void update(Supplier supplier) {
        SupplierJpaEntity entity = repository.findById(supplier.code().value())
                .orElseThrow(() -> new SupplierNotFoundException(supplier.code()));
        entity.apply(supplier.profile());
        repository.save(entity);
    }
}
