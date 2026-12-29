package com.example.inventory.chapter12.notice.service;

import com.example.inventory.chapter12.notice.persistence.Notice;
import com.example.inventory.chapter12.notice.persistence.NoticeRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 리포지토리를 바로 쓴다. 구현이 하나뿐이고 바꿀 계획도 없어 포트를 두지 않는다. */
@Service
@Transactional
public class NoticeService {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Seoul");

    private final NoticeRepository noticeRepository;
    private final Clock clock;

    public NoticeService(NoticeRepository noticeRepository, Clock clock) {
        this.noticeRepository = noticeRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<NoticeView> findCurrent() {
        LocalDate today = LocalDate.now(clock.withZone(BUSINESS_ZONE));
        return noticeRepository.findByExpiresOnGreaterThanEqualOrderByIdDesc(today).stream()
                .map(NoticeView::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public NoticeView get(long id) {
        return NoticeView.from(find(id));
    }

    public NoticeView create(NoticeForm form) {
        return NoticeView.from(noticeRepository.save(new Notice(form.title(), form.body(), form.expiresOn())));
    }

    public NoticeView edit(long id, NoticeForm form) {
        Notice notice = find(id);
        notice.edit(form.title(), form.body(), form.expiresOn());
        return NoticeView.from(notice);
    }

    public void delete(long id) {
        noticeRepository.delete(find(id));
    }

    private Notice find(long id) {
        return noticeRepository.findById(id).orElseThrow(() -> new NoticeNotFoundException(id));
    }
}
