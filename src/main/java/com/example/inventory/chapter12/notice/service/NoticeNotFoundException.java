package com.example.inventory.chapter12.notice.service;

public class NoticeNotFoundException extends RuntimeException {

    public NoticeNotFoundException(long id) {
        super("공지가 없습니다: " + id);
    }
}
