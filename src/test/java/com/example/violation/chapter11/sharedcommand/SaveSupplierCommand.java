package com.example.violation.chapter11.sharedcommand;

import com.example.inventory.chapter11.supplier.domain.BusinessNumber;
import com.example.inventory.chapter11.supplier.domain.SupplierCode;
import com.example.inventory.chapter11.supplier.domain.SupplierProfile;

/** 일부러 잘못 만든 코드: 등록과 수정이 함께 쓴다. 수정에는 사업자등록번호가 없어 null을 막을 수 없다. */
public record SaveSupplierCommand(SupplierCode code, BusinessNumber businessNumber, SupplierProfile profile) {
}
