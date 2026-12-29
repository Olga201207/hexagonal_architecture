package com.example.inventory.domain;

public class IdempotencyKeyConflictException extends InventoryException {

    public IdempotencyKeyConflictException(IdempotencyKey key) {
        super("멱등키 %s은(는) 다른 내용의 요청에 이미 쓰였습니다.".formatted(key.value()));
    }
}
