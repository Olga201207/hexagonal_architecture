package com.example.inventory.chapter05.adapter.in.web;

import com.example.inventory.chapter04.application.port.in.InvalidCommandException;
import com.example.inventory.chapter04.domain.IdempotencyKeyConflictException;
import com.example.inventory.chapter04.domain.InsufficientStockException;
import com.example.inventory.chapter04.domain.StockNotFoundException;
import java.net.URI;
import java.util.List;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.validation.method.ParameterErrors;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * 도메인 예외를 HTTP로 번역하는 유일한 곳이다.
 * 깨진 JSON, 빠진 헤더 같은 스프링 MVC 예외는 부모 클래스가 ProblemDetail로 바꾼다.
 */
@RestControllerAdvice
class WebExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(WebExceptionHandler.class);

    @ExceptionHandler
    ProblemDetail handle(InvalidCommandException e) {
        return problem(HttpStatus.BAD_REQUEST, "invalid-request", "잘못된 요청", e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail handle(StockNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "stock-not-found", "재고 없음", e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail handle(InsufficientStockException e) {
        ProblemDetail problem = problem(HttpStatus.CONFLICT, "insufficient-stock", "재고 부족", e.getMessage());
        problem.setProperty("requested", e.requested().value());
        problem.setProperty("onHand", e.onHand().value());
        return problem;
    }

    @ExceptionHandler
    ProblemDetail handle(IdempotencyKeyConflictException e) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, "idempotency-key-conflict", "멱등키 충돌", e.getMessage());
    }

    /** 예상하지 못한 예외의 메시지는 로그에만 남기고 응답에는 넣지 않는다. */
    @ExceptionHandler
    ProblemDetail handle(Exception e) {
        log.error("처리하지 못한 예외", e);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "internal-error", "서버 오류", "요청을 처리하지 못했습니다.");
    }

    /** 핸들러 파라미터에 제약이 하나라도 있으면 본문 오류까지 이 예외로 모인다. */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(
            HandlerMethodValidationException e, HttpHeaders headers, HttpStatusCode status, WebRequest request
    ) {
        List<Violation> violations = e.getParameterValidationResults().stream()
                .flatMap(WebExceptionHandler::violations)
                .toList();
        return handleExceptionInternal(e, validationProblem(violations), headers, status, request);
    }

    /** 제약이 {@code @Valid} 본문에만 있으면 이 예외가 난다. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException e, HttpHeaders headers, HttpStatusCode status, WebRequest request
    ) {
        List<Violation> violations = violations(e.getBindingResult()).toList();
        return handleExceptionInternal(e, validationProblem(violations), headers, status, request);
    }

    private static Stream<Violation> violations(ParameterValidationResult result) {
        if (result instanceof ParameterErrors body) {
            return violations((Errors) body);
        }
        String name = nameSeenByClient(result.getMethodParameter());
        return result.getResolvableErrors().stream()
                .map(error -> new Violation(name, error.getDefaultMessage()));
    }

    private static Stream<Violation> violations(Errors errors) {
        return errors.getFieldErrors().stream()
                .map(error -> new Violation(error.getField(), error.getDefaultMessage()));
    }

    private static String nameSeenByClient(MethodParameter parameter) {
        RequestHeader header = parameter.getParameterAnnotation(RequestHeader.class);
        return header != null && !header.name().isEmpty() ? header.name() : parameter.getParameterName();
    }

    private static ProblemDetail validationProblem(List<Violation> violations) {
        ProblemDetail problem = problem(
                HttpStatus.BAD_REQUEST, "invalid-request", "잘못된 요청", "요청 값이 올바르지 않습니다.");
        problem.setProperty("errors", violations);
        return problem;
    }

    private static ProblemDetail problem(HttpStatus status, String type, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create("/problems/" + type));
        problem.setTitle(title);
        return problem;
    }

    record Violation(String field, String message) {
    }
}
