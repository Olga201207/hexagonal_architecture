package com.example.inventory.chapter04.domain;

public class IdempotencyKeyConflictException extends InventoryException {

    private final IdempotencyKey idempotencyKey;

    public IdempotencyKeyConflictException(IdempotencyKey idempotencyKey) {
        super("이미 다른 내용의 요청에 쓰인 멱등키입니다: " + idempotencyKey.value());
        this.idempotencyKey = idempotencyKey;
    }

    public IdempotencyKey idempotencyKey() {
        return idempotencyKey;
    }
}
