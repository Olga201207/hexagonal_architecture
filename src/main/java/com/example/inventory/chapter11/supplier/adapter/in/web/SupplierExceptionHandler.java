package com.example.inventory.chapter11.supplier.adapter.in.web;

import com.example.inventory.chapter11.supplier.domain.DuplicateSupplierException;
import com.example.inventory.chapter11.supplier.domain.SupplierNotFoundException;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** 형식 오류는 스프링이 400으로 바꾼다(spring.mvc.problemdetails.enabled). */
@RestControllerAdvice
class SupplierExceptionHandler {

    @ExceptionHandler
    ProblemDetail handle(DuplicateSupplierException e) {
        return problem(HttpStatus.CONFLICT, "duplicate-supplier", "이미 등록된 공급사", e);
    }

    @ExceptionHandler
    ProblemDetail handle(SupplierNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "supplier-not-found", "공급사 없음", e);
    }

    private static ProblemDetail problem(HttpStatus status, String type, String title, Exception e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, e.getMessage());
        problem.setType(URI.create("/problems/" + type));
        problem.setTitle(title);
        return problem;
    }
}
