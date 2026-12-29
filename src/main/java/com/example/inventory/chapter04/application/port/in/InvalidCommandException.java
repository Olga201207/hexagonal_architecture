package com.example.inventory.chapter04.application.port.in;

/** 현재 상태를 보지 않고도 실행할 수 없다고 판단되는 입력. */
public class InvalidCommandException extends IllegalArgumentException {

    public InvalidCommandException(String message) {
        super(message);
    }
}
