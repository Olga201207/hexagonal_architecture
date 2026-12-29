package com.example.inventory.chapter11.supplier.domain;

import java.util.Objects;

/** 물건을 공급하는 회사. 사업자등록번호는 등록할 때만 정한다. */
public record Supplier(SupplierCode code, BusinessNumber businessNumber, SupplierProfile profile) {

    public Supplier {
        Objects.requireNonNull(code, "공급사 코드는 필수입니다.");
        Objects.requireNonNull(businessNumber, "사업자등록번호는 필수입니다.");
        Objects.requireNonNull(profile, "공급사 정보는 필수입니다.");
    }

    public Supplier withProfile(SupplierProfile newProfile) {
        return new Supplier(code, businessNumber, newProfile);
    }
}
