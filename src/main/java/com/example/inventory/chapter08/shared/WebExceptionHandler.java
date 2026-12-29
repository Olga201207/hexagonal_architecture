package com.example.inventory.chapter08.shared;

import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** 네 전략이 함께 쓴다. 형식 오류는 부모 클래스가 400으로 바꾼다. */
@RestControllerAdvice
class WebExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler
    ProblemDetail handle(WarehouseNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "warehouse-not-found", "창고 없음", e);
    }

    @ExceptionHandler
    ProblemDetail handle(WarehouseClosedException e) {
        return problem(HttpStatus.CONFLICT, "warehouse-closed", "폐쇄된 창고", e);
    }

    private static ProblemDetail problem(HttpStatus status, String type, String title, Exception e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, e.getMessage());
        problem.setType(URI.create("/problems/" + type));
        problem.setTitle(title);
        return problem;
    }
}
