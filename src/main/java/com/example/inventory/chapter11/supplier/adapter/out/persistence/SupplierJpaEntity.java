package com.example.inventory.chapter11.supplier.adapter.out.persistence;

import com.example.inventory.chapter11.supplier.domain.BusinessNumber;
import com.example.inventory.chapter11.supplier.domain.Supplier;
import com.example.inventory.chapter11.supplier.domain.SupplierCode;
import com.example.inventory.chapter11.supplier.domain.SupplierProfile;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import org.springframework.data.domain.Persistable;

/**
 * 코드를 직접 정하는 엔티티라서 Persistable로 새 행인지 알려 준다.
 * 알려 주지 않으면 save()가 이미 있는 공급사를 오류 없이 덮어쓴다.
 */
@Entity
@Table(name = "supplier")
class SupplierJpaEntity implements Persistable<String> {

    @Id
    @Column(length = 32)
    private String code;

    @Column(nullable = false, updatable = false, length = 10)
    private String businessNumber;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 254)
    private String orderEmail;

    @Transient
    private boolean isNew = true;

    protected SupplierJpaEntity() {
    }

    SupplierJpaEntity(Supplier supplier) {
        this.code = supplier.code().value();
        this.businessNumber = supplier.businessNumber().value();
        apply(supplier.profile());
    }

    void apply(SupplierProfile profile) {
        this.name = profile.name();
        this.orderEmail = profile.orderEmail();
    }

    Supplier toDomain() {
        return new Supplier(
                new SupplierCode(code), new BusinessNumber(businessNumber), new SupplierProfile(name, orderEmail));
    }

    @Override
    public String getId() {
        return code;
    }

    @Override
    public boolean isNew() {
        return isNew;
    }

    @PostLoad
    @PostPersist
    void markNotNew() {
        this.isNew = false;
    }
}
