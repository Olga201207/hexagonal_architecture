package com.example.inventory.chapter12.notice.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.inventory.chapter12.notice.persistence.Notice;
import com.example.inventory.chapter12.notice.persistence.NoticeRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.test.context.ActiveProfiles;

/** 공지에서 틀릴 수 있는 곳은 조회 조건이다. 그래서 리포지토리 대역 없이 DB까지 함께 테스트한다. */
@Tag("integration")
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@ActiveProfiles("chapter12")
class NoticeServiceTest {

    // 서울은 이미 1월 15일이지만 UTC로는 아직 14일이다.
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-01-14T15:30:00Z"), ZoneOffset.UTC);

    @Autowired
    private NoticeRepository noticeRepository;

    private NoticeService noticeService;

    @BeforeEach
    void setUp() {
        noticeService = new NoticeService(noticeRepository, CLOCK);
    }

    @Test
    void 서울_날짜로_만료일_당일까지_최근에_등록한_공지부터_보여_준다() {
        save("어제 만료", LocalDate.of(2026, 1, 14));
        save("오늘 만료", LocalDate.of(2026, 1, 15));
        save("내일 만료", LocalDate.of(2026, 1, 16));

        assertThat(noticeService.findCurrent())
                .extracting(NoticeView::title)
                .containsExactly("내일 만료", "오늘 만료");
    }

    private void save(String title, LocalDate expiresOn) {
        noticeRepository.save(new Notice(title, "본문", expiresOn));
    }
}
