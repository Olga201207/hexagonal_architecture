package com.example.inventory.chapter12;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/** 스타일이 다른 두 모듈이 한 앱과 한 DB에서 함께 동작하는지 확인한다. */
@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("chapter12")
class Chapter12ApplicationTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void setUp() {
        jdbc.update("DELETE FROM notice");
        jdbc.update("DELETE FROM stock_transfer");
        jdbc.update("UPDATE stock SET on_hand = 100 WHERE warehouse_id = 'SEOUL-1'");
        jdbc.update("UPDATE stock SET on_hand = 0 WHERE warehouse_id = 'BUSAN-1'");
    }

    @Test
    void 헥사고날_모듈은_재고를_옮기고_같은_요청을_두_번_처리하지_않는다() {
        assertThat(transfer("key-1", 30)).hasStatus(HttpStatus.CREATED);
        assertThat(transfer("key-1", 30)).hasStatus(HttpStatus.CREATED);

        assertThat(mvc.get().uri("/warehouses/SEOUL-1/stocks/KB-87"))
                .bodyJson().extractingPath("$.onHand").isEqualTo(70);
        assertThat(mvc.get().uri("/warehouses/BUSAN-1/stocks/KB-87"))
                .bodyJson().extractingPath("$.onHand").isEqualTo(30);
    }

    @Test
    void 헥사고날_모듈은_보유_수량을_넘는_이동을_거절한다() {
        assertThat(transfer("key-1", 101)).hasStatus(HttpStatus.CONFLICT);
    }

    @Test
    void 계층형_모듈은_공지를_등록하고_고치고_지운다() {
        assertThat(mvc.post().uri("/notices").contentType(MediaType.APPLICATION_JSON).content(notice("정기 점검")))
                .hasStatus(HttpStatus.CREATED);
        long id = jdbc.queryForObject("SELECT id FROM notice", Long.class);

        assertThat(mvc.put().uri("/notices/{id}", id).contentType(MediaType.APPLICATION_JSON).content(notice("점검 연기")))
                .hasStatusOk();
        assertThat(mvc.get().uri("/notices"))
                .bodyJson().extractingPath("$[*].title").asArray().containsExactly("점검 연기");

        assertThat(mvc.delete().uri("/notices/{id}", id)).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(mvc.get().uri("/notices/{id}", id)).hasStatus(HttpStatus.NOT_FOUND)
                .bodyJson().extractingPath("$.type").isEqualTo("/problems/notice-not-found");
    }

    @Test
    void 두_모듈의_입력_오류는_같은_모양으로_응답한다() {
        assertThat(mvc.post().uri("/notices").contentType(MediaType.APPLICATION_JSON).content(notice(" ")))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson().extractingPath("$.errors[0].field").isEqualTo("title");
        assertThat(transfer("key-1", 0))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson().extractingPath("$.errors[0].field").isEqualTo("quantity");
    }

    private MvcTestResult transfer(String key, long quantity) {
        return mvc.post().uri("/stock-transfers").header("Idempotency-Key", key)
                .contentType(MediaType.APPLICATION_JSON).content("""
                        {"fromWarehouseId": "SEOUL-1", "toWarehouseId": "BUSAN-1", "sku": "KB-87", "quantity": %d}
                        """.formatted(quantity)).exchange();
    }

    private static String notice(String title) {
        return """
                {"title": "%s", "body": "토요일 02시부터 04시까지", "expiresOn": "2999-12-31"}
                """.formatted(title);
    }
}
