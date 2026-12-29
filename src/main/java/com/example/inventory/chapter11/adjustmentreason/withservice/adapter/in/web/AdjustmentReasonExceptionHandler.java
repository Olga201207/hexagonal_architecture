package com.example.inventory.chapter11.adjustmentreason.withservice.adapter.in.web;

import com.example.inventory.chapter11.adjustmentreason.withservice.domain.AdjustmentReasonInUseException;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class AdjustmentReasonExceptionHandler {

    @ExceptionHandler
    ProblemDetail handle(AdjustmentReasonInUseException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
        problem.setType(URI.create("/problems/adjustment-reason-in-use"));
        problem.setTitle("사용 중인 조정 사유");
        return problem;
    }
}
