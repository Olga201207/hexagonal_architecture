package com.example.inventory.chapter11.supplier.adapter.in.web;

import com.example.inventory.chapter11.supplier.application.RegisterSupplierCommand;
import com.example.inventory.chapter11.supplier.domain.BusinessNumber;
import com.example.inventory.chapter11.supplier.domain.SupplierCode;
import com.example.inventory.chapter11.supplier.domain.SupplierProfile;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

record RegisterSupplierRequest(
        @NotNull(message = "필수입니다.")
        @Pattern(regexp = SupplierCode.REGEXP, message = "영문 대문자, 숫자, 하이픈으로 1~32자여야 합니다.") String code,

        @NotNull(message = "필수입니다.")
        @Pattern(regexp = BusinessNumber.REGEXP, message = "숫자 10자리여야 합니다.") String businessNumber,

        @NotBlank(message = "필수입니다.")
        @Size(max = SupplierProfile.MAX_NAME_LENGTH, message = "100자 이하여야 합니다.") String name,

        @NotBlank(message = "필수입니다.")
        @Email(message = "이메일 형식이어야 합니다.")
        @Size(max = SupplierProfile.MAX_EMAIL_LENGTH, message = "254자 이하여야 합니다.") String orderEmail
) {

    RegisterSupplierCommand toCommand() {
        return new RegisterSupplierCommand(
                new SupplierCode(code), new BusinessNumber(businessNumber), new SupplierProfile(name, orderEmail));
    }
}
