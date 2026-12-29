package com.example.inventory.chapter12.notice.service;

import com.example.inventory.chapter12.notice.persistence.Notice;
import java.time.LocalDate;

/** 응답 본문을 겸하는 출력. 엔티티를 그대로 내보내면 컬럼을 바꿀 때 API도 함께 바뀐다. */
public record NoticeView(long id, String title, String body, LocalDate expiresOn) {

    static NoticeView from(Notice notice) {
        return new NoticeView(notice.getId(), notice.getTitle(), notice.getBody(), notice.getExpiresOn());
    }
}
