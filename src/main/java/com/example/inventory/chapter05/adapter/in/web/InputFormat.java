package com.example.inventory.chapter05.adapter.in.web;

/**
 * API가 받는 문자열 형식.
 * 도메인 값 객체의 규칙과 일부러 중복한다. 값 객체까지 가면 IllegalArgumentException이 되어 500으로 응답한다.
 */
final class InputFormat {

    static final String CODE = "[A-Z0-9-]{1,32}";
    static final String CODE_MESSAGE = "영문 대문자, 숫자, 하이픈으로 1~32자여야 합니다.";
    static final String IDEMPOTENCY_KEY = "[!-~]{1,64}";
    static final String IDEMPOTENCY_KEY_MESSAGE = "공백 없는 ASCII 1~64자여야 합니다.";

    private InputFormat() {
    }
}
