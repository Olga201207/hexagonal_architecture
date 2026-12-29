package com.example.inventory.chapter02.application.port.in;

/** 예측을 쓸 수 없다는 사실만 알린다. HTTP나 예측 회사의 오류 형식은 cause에만 남는다. */
public class DemandForecastUnavailableException extends RuntimeException {

    public DemandForecastUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
