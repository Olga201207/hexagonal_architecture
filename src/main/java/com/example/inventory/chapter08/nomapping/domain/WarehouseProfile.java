package com.example.inventory.chapter08.nomapping.domain;

import jakarta.persistence.Embeddable;

/** 운영자가 바꿀 수 있는 창고 정보. */
@Embeddable
public record WarehouseProfile(String name, String alias) {

    public WarehouseProfile {
        if (name == null || name.isBlank() || name.length() > 100) {
            throw new IllegalArgumentException("창고 이름은 1~100자여야 합니다");
        }
        if (alias != null && (alias.isBlank() || alias.length() > 30)) {
            throw new IllegalArgumentException("별칭은 1~30자여야 합니다");
        }
    }
}
