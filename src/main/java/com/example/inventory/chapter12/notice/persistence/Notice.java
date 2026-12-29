package com.example.inventory.chapter12.notice.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** 지킬 업무 규칙이 없어 도메인 모델을 따로 두지 않는다. 규칙이 하나쯤 생기면 이 클래스의 메서드로 넣는다. */
@Entity
@Table(name = "notice")
public class Notice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 2000)
    private String body;

    @Column(nullable = false)
    private LocalDate expiresOn;

    protected Notice() {
    }

    public Notice(String title, String body, LocalDate expiresOn) {
        edit(title, body, expiresOn);
    }

    public void edit(String title, String body, LocalDate expiresOn) {
        this.title = title;
        this.body = body;
        this.expiresOn = expiresOn;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public LocalDate getExpiresOn() {
        return expiresOn;
    }
}
