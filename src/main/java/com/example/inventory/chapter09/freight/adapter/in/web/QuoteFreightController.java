package com.example.inventory.chapter09.freight.adapter.in.web;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter09.common.WebAdapter;
import com.example.inventory.chapter09.freight.application.port.in.FreightRateUnavailableException;
import com.example.inventory.chapter09.freight.application.port.in.QuoteFreightCommand;
import com.example.inventory.chapter09.freight.application.port.in.QuoteFreightUseCase;
import com.example.inventory.chapter09.freight.domain.FreightQuote;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.net.URI;
import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;

@WebAdapter
class QuoteFreightController {

    private static final Logger log = LoggerFactory.getLogger(QuoteFreightController.class);

    private final QuoteFreightUseCase quoteFreightUseCase;

    QuoteFreightController(QuoteFreightUseCase quoteFreightUseCase) {
        this.quoteFreightUseCase = quoteFreightUseCase;
    }

    @PostMapping("/freight-quotes")
    @ResponseStatus(HttpStatus.CREATED)
    Response quote(@Valid @RequestBody Request request) {
        return Response.from(quoteFreightUseCase.quote(request.toCommand()));
    }

    /** 컨트롤러 안의 핸들러가 5장의 공통 핸들러보다 먼저 선택된다. 없으면 공통 핸들러가 500으로 응답한다. */
    @ExceptionHandler
    ProblemDetail handle(FreightRateUnavailableException e) {
        log.warn("운임 요율 조회 실패", e);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.SERVICE_UNAVAILABLE, "운임 요율을 가져오지 못했습니다. 잠시 뒤 다시 시도해 주세요.");
        problem.setType(URI.create("/problems/freight-rate-unavailable"));
        problem.setTitle("운임 조회 불가");
        return problem;
    }

    record Request(
            @NotNull(message = "필수입니다.")
            @Pattern(regexp = CODE, message = CODE_MESSAGE) String fromWarehouseId,

            @NotNull(message = "필수입니다.")
            @Pattern(regexp = CODE, message = CODE_MESSAGE) String toWarehouseId,

            @NotNull(message = "필수입니다.")
            @Positive(message = "1 이상이어야 합니다.")
            @Max(value = 1_000_000, message = "1,000,000 이하여야 합니다.") Long quantity
    ) {

        private static final String CODE = "[A-Z0-9-]{1,32}";
        private static final String CODE_MESSAGE = "영문 대문자, 숫자, 하이픈으로 1~32자여야 합니다.";

        QuoteFreightCommand toCommand() {
            return new QuoteFreightCommand(
                    new WarehouseId(fromWarehouseId), new WarehouseId(toWarehouseId), new Quantity(quantity));
        }
    }

    record Response(UUID quoteId, long wonPerUnit, long totalWon, Instant quotedAt) {

        static Response from(FreightQuote quote) {
            return new Response(quote.id(), quote.rate().wonPerUnit(), quote.totalWon(), quote.quotedAt());
        }
    }
}
