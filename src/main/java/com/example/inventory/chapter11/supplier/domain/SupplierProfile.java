package com.example.inventory.chapter11.supplier.domain;

/** 등록한 뒤에도 바꿀 수 있는 정보. */
public record SupplierProfile(String name, String orderEmail) {

    public static final int MAX_NAME_LENGTH = 100;
    public static final int MAX_EMAIL_LENGTH = 254;

    public SupplierProfile {
        if (name == null || name.isBlank() || name.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("공급사 이름은 1~100자여야 합니다.");
        }
        if (orderEmail == null || orderEmail.isBlank() || orderEmail.length() > MAX_EMAIL_LENGTH) {
            throw new IllegalArgumentException("발주 이메일은 1~254자여야 합니다.");
        }
    }
}
