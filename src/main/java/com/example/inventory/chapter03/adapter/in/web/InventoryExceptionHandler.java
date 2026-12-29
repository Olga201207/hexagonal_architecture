package com.example.inventory.chapter03.adapter.in.web;

import com.example.inventory.chapter03.application.port.in.StockNotFoundException;
import com.example.inventory.chapter03.domain.InsufficientStockException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(basePackageClasses = InventoryExceptionHandler.class)
class InventoryExceptionHandler {

    @ExceptionHandler
    ProblemDetail handle(StockNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail handle(InsufficientStockException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }
}
