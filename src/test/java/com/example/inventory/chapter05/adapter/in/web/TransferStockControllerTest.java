package com.example.inventory.chapter05.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

import com.example.inventory.chapter04.application.port.in.TransferStockCommand;
import com.example.inventory.chapter04.application.port.in.TransferStockResult;
import com.example.inventory.chapter04.application.port.in.TransferStockUseCase;
import com.example.inventory.chapter04.domain.IdempotencyKey;
import com.example.inventory.chapter04.domain.IdempotencyKeyConflictException;
import com.example.inventory.chapter04.domain.InsufficientStockException;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.StockNotFoundException;
import com.example.inventory.chapter04.domain.StockTransferId;
import com.example.inventory.chapter04.domain.WarehouseId;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

@Tag("integration")
@WebMvcTest(TransferStockController.class)
@ActiveProfiles("chapter05")
class TransferStockControllerTest {

    private static final StockId STOCK_ID = new StockId(new WarehouseId("SEOUL-1"), new Sku("SKU-1"));
    private static final String VALID_BODY = body("10");

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private TransferStockUseCase transferStockUseCase;

    @Test
    void 요청을_커맨드로_바꿔_호출하고_결과를_201로_반환한다() {
        TransferStockCommand expected = new TransferStockCommand(
                new IdempotencyKey("key-1"),
                new Sku("SKU-1"),
                new WarehouseId("SEOUL-1"),
                new WarehouseId("BUSAN-1"),
                new Quantity(10));
        UUID transferId = UUID.fromString("0b0e7c1e-6a51-4f0e-9d0b-1f6d3f1c2a77");
        given(transferStockUseCase.transfer(expected)).willReturn(
                new TransferStockResult(new StockTransferId(transferId), Instant.parse("2026-01-02T03:04:05Z")));

        assertThat(post(VALID_BODY))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .isStrictlyEqualTo("""
                        {
                          "transferId": "0b0e7c1e-6a51-4f0e-9d0b-1f6d3f1c2a77",
                          "transferredAt": "2026-01-02T03:04:05Z"
                        }
                        """);
    }

    @Test
    void 필수_값이_없으면_필드별_오류를_담아_400을_반환한다() {
        MvcTestResult result = post("{}");

        assertProblem(result, HttpStatus.BAD_REQUEST, "/problems/invalid-request");
        assertThat(result).bodyJson().extractingPath("$.errors[*].field").asArray()
                .containsExactlyInAnyOrder("fromWarehouseId", "toWarehouseId", "sku", "quantity");
        thenUseCaseIsNotCalled();
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1"})
    void 수량이_1보다_작으면_400을_반환한다(String quantity) {
        MvcTestResult result = post(body(quantity));

        assertProblem(result, HttpStatus.BAD_REQUEST, "/problems/invalid-request");
        assertThat(result).bodyJson().extractingPath("$.errors[0].field").isEqualTo("quantity");
        thenUseCaseIsNotCalled();
    }

    @ParameterizedTest
    @ValueSource(strings = {"1.5", "\"열 개\"", "{"})
    void 읽을_수_없는_본문이면_400을_반환한다(String quantity) {
        assertThat(post(body(quantity)))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
        thenUseCaseIsNotCalled();
    }

    @Test
    void 멱등키_헤더가_없으면_400을_반환한다() {
        assertThat(mvc.post().uri("/stock-transfers")
                .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY).exchange())
                .hasStatus(HttpStatus.BAD_REQUEST)
                .hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
        thenUseCaseIsNotCalled();
    }

    @Test
    void 멱등키_형식이_틀리면_헤더_이름을_담아_400을_반환한다() {
        MvcTestResult result = post("key 1", VALID_BODY);

        assertProblem(result, HttpStatus.BAD_REQUEST, "/problems/invalid-request");
        assertThat(result).bodyJson().extractingPath("$.errors[0].field").isEqualTo("Idempotency-Key");
        thenUseCaseIsNotCalled();
    }

    @Test
    void SKU_형식이_틀리면_값_객체까지_가지_않고_400을_반환한다() {
        MvcTestResult result = post(VALID_BODY.replace("SKU-1", "sku_1"));

        assertProblem(result, HttpStatus.BAD_REQUEST, "/problems/invalid-request");
        assertThat(result).bodyJson().extractingPath("$.errors[0].field").isEqualTo("sku");
        thenUseCaseIsNotCalled();
    }

    @Test
    void 출발과_도착_창고가_같으면_커맨드의_검증이_400으로_바뀐다() {
        MvcTestResult result = post("""
                {"fromWarehouseId": "SEOUL-1", "toWarehouseId": "SEOUL-1", "sku": "SKU-1", "quantity": 10}
                """);

        assertProblem(result, HttpStatus.BAD_REQUEST, "/problems/invalid-request");
        thenUseCaseIsNotCalled();
    }

    @Test
    void 재고가_부족하면_수량_정보를_담아_409를_반환한다() {
        given(transferStockUseCase.transfer(any())).willThrow(new InsufficientStockException(STOCK_ID, new Quantity(10), new Quantity(3)));

        MvcTestResult result = post(VALID_BODY);

        assertProblem(result, HttpStatus.CONFLICT, "/problems/insufficient-stock");
        assertThat(result).bodyJson().extractingPath("$.requested").isEqualTo(10);
        assertThat(result).bodyJson().extractingPath("$.onHand").isEqualTo(3);
    }

    @Test
    void 창고에_재고가_없으면_404를_반환한다() {
        given(transferStockUseCase.transfer(any())).willThrow(new StockNotFoundException(STOCK_ID));

        assertProblem(post(VALID_BODY), HttpStatus.NOT_FOUND, "/problems/stock-not-found");
    }

    @Test
    void 멱등키를_다른_내용에_다시_쓰면_422를_반환한다() {
        given(transferStockUseCase.transfer(any())).willThrow(
                new IdempotencyKeyConflictException(new IdempotencyKey("key-1")));

        assertProblem(post(VALID_BODY), HttpStatus.UNPROCESSABLE_CONTENT, "/problems/idempotency-key-conflict");
    }

    @Test
    void 예상하지_못한_예외는_내부_메시지를_숨기고_500을_반환한다() {
        given(transferStockUseCase.transfer(any())).willThrow(new IllegalArgumentException("secret-table"));

        MvcTestResult result = post(VALID_BODY);

        assertProblem(result, HttpStatus.INTERNAL_SERVER_ERROR, "/problems/internal-error");
        assertThat(result).bodyText().doesNotContain("secret-table");
    }

    private MvcTestResult post(String body) {
        return post("key-1", body);
    }

    private MvcTestResult post(String idempotencyKey, String body) {
        return mvc.post().uri("/stock-transfers")
                .header("Idempotency-Key", idempotencyKey)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .exchange();
    }

    private void thenUseCaseIsNotCalled() {
        then(transferStockUseCase).shouldHaveNoInteractions();
    }

    private static void assertProblem(MvcTestResult result, HttpStatus status, String type) {
        assertThat(result)
                .hasStatus(status)
                .hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON)
                .bodyJson().extractingPath("$.type").isEqualTo(type);
    }

    private static String body(String quantity) {
        return """
                {"fromWarehouseId": "SEOUL-1", "toWarehouseId": "BUSAN-1", "sku": "SKU-1", "quantity": %s}
                """.formatted(quantity);
    }
}
