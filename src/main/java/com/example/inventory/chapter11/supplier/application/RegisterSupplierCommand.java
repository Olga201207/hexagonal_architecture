package com.example.inventory.chapter11.supplier.application;

import com.example.inventory.chapter11.supplier.domain.BusinessNumber;
import com.example.inventory.chapter11.supplier.domain.SupplierCode;
import com.example.inventory.chapter11.supplier.domain.SupplierProfile;
import java.util.Objects;

/** 포트가 없으므로 port/in이 아니라 서비스 옆에 둔다. */
public record RegisterSupplierCommand(SupplierCode code, BusinessNumber businessNumber, SupplierProfile profile) {

    public RegisterSupplierCommand {
        Objects.requireNonNull(code, "공급사 코드는 필수입니다.");
        Objects.requireNonNull(businessNumber, "사업자등록번호는 필수입니다.");
        Objects.requireNonNull(profile, "공급사 정보는 필수입니다.");
    }
}
