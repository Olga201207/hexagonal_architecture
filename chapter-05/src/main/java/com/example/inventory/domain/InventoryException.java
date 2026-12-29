package com.example.inventory.domain;

/** 업무 규칙 위반의 상위 타입. HTTP 상태 코드는 모른다. */
public abstract class InventoryException extends RuntimeException {

    protected InventoryException(String message) {
        super(message);
    }
}
