package com.example.inventory.chapter03.domain;

/** 재고를 세는 최소 상품 단위의 코드. */
public record Sku(String value) {

    public Sku {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("SKU는 비어 있을 수 없습니다");
        }
    }
}
