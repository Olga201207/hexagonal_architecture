package com.example.inventory.application.port.in;

/**
 * 커맨드를 만들 수 없는 입력이다.
 * IllegalArgumentException 전체를 400으로 바꾸면 서버 버그까지 클라이언트 잘못이 되므로 타입을 따로 둔다.
 */
public class InvalidCommandException extends IllegalArgumentException {

    public InvalidCommandException(String message) {
        super(message);
    }
}
