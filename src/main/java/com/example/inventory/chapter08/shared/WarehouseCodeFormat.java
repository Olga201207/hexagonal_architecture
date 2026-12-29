package com.example.inventory.chapter08.shared;

/** API가 받는 창고 코드 형식. 값 객체까지 가면 500이 되므로 웹에서 먼저 막는다. */
public final class WarehouseCodeFormat {

    public static final String REGEXP = "[A-Z0-9-]{1,32}";
    public static final String MESSAGE = "영문 대문자, 숫자, 하이픈으로 1~32자여야 합니다.";

    private WarehouseCodeFormat() {
    }
}
