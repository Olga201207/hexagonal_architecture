package com.example.inventory.chapter11.supplier.adapter.in.web;

import com.example.inventory.chapter11.supplier.application.UpdateSupplierCommand;
import com.example.inventory.chapter11.supplier.domain.SupplierCode;
import com.example.inventory.chapter11.supplier.domain.SupplierProfile;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record UpdateSupplierRequest(
        @NotBlank(message = "필수입니다.")
        @Size(max = SupplierProfile.MAX_NAME_LENGTH, message = "100자 이하여야 합니다.") String name,

        @NotBlank(message = "필수입니다.")
        @Email(message = "이메일 형식이어야 합니다.")
        @Size(max = SupplierProfile.MAX_EMAIL_LENGTH, message = "254자 이하여야 합니다.") String orderEmail
) {

    UpdateSupplierCommand toCommand(String code) {
        return new UpdateSupplierCommand(new SupplierCode(code), new SupplierProfile(name, orderEmail));
    }
}
