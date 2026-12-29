package com.example.inventory.chapter12.notice.web;

import com.example.inventory.chapter12.notice.service.NoticeForm;
import com.example.inventory.chapter12.notice.service.NoticeNotFoundException;
import com.example.inventory.chapter12.notice.service.NoticeService;
import com.example.inventory.chapter12.notice.service.NoticeView;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/notices")
class NoticeController {

    private final NoticeService noticeService;

    NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @GetMapping
    List<NoticeView> findCurrent() {
        return noticeService.findCurrent();
    }

    @GetMapping("/{id}")
    NoticeView get(@PathVariable("id") long id) {
        return noticeService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    NoticeView create(@Valid @RequestBody NoticeForm form) {
        return noticeService.create(form);
    }

    @PutMapping("/{id}")
    NoticeView edit(@PathVariable("id") long id, @Valid @RequestBody NoticeForm form) {
        return noticeService.edit(id, form);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable("id") long id) {
        noticeService.delete(id);
    }

    /** 컨트롤러 안에 두면 모든 예외를 받는 5장의 공통 처리보다 먼저 적용되고, 5장 코드도 고치지 않는다. */
    @ExceptionHandler
    ProblemDetail handle(NoticeNotFoundException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        problem.setType(URI.create("/problems/notice-not-found"));
        problem.setTitle("공지 없음");
        return problem;
    }
}
