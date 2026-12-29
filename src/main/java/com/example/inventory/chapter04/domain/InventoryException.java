package com.example.inventory.chapter04.domain;

/** 업무 규칙 위반. 입력 형식 오류(IllegalArgumentException)와 구분하기 위한 상위 타입이다. */
public abstract class InventoryException extends RuntimeException {

    protected InventoryException(String message) {
        super(message);
    }
}
