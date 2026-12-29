package com.example.inventory.chapter12.notice.persistence;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NoticeRepository extends JpaRepository<Notice, Long> {

    /** 만료일 당일까지 보인다. */
    List<Notice> findByExpiresOnGreaterThanEqualOrderByIdDesc(LocalDate today);
}
