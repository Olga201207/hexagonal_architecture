package com.example.inventory.chapter11.supplier.application;

import com.example.inventory.chapter11.supplier.domain.SupplierCode;
import com.example.inventory.chapter11.supplier.domain.SupplierProfile;
import java.util.Objects;

/** 사업자등록번호는 바꿀 수 없어 받지 않는다. 등록과 나눈 이유는 docs/adr/0002에 있다. */
public record UpdateSupplierCommand(SupplierCode code, SupplierProfile profile) {

    public UpdateSupplierCommand {
        Objects.requireNonNull(code, "공급사 코드는 필수입니다.");
        Objects.requireNonNull(profile, "공급사 정보는 필수입니다.");
    }
}
