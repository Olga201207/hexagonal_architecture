package com.example.inventory.chapter09;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.inventory.chapter09.support.MySqlTestConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.client.RestTestClient;

/** 앱 전체를 띄우고 실제 HTTP 요청이 MySQL까지 반영되는지 본다. 목을 하나도 쓰지 않는다. */
@Tag("integration")
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles({"chapter09", "local"})
@Import(MySqlTestConfiguration.class)
class Chapter09ApplicationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private RestTestClient client;

    @BeforeEach
    void setUp() {
        client = RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
        jdbcTemplate.update("DELETE FROM stock_transfer");
        jdbcTemplate.update("DELETE FROM freight_quote");
        jdbcTemplate.update("UPDATE stock SET on_hand = 100 WHERE warehouse_id = 'SEOUL-1'");
        jdbcTemplate.update("UPDATE stock SET on_hand = 0 WHERE warehouse_id = 'BUSAN-1'");
    }

    @Test
    void 이동_요청이_DB에_반영되고_조회_API에도_보인다() {
        transfer("key-1", "30").expectStatus().isCreated();

        assertThat(onHand("SEOUL-1")).isEqualTo(70);
        assertThat(onHand("BUSAN-1")).isEqualTo(30);
        assertThat(count("stock_transfer")).isEqualTo(1);
        client.get().uri("/warehouses/BUSAN-1/stocks/KB-87").exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.onHand").isEqualTo(30);
    }

    @Test
    void 같은_요청을_다시_보내면_같은_응답을_받고_재고는_한_번만_움직인다() {
        String first = transfer("key-1", "30").expectBody(String.class).returnResult().getResponseBody();
        String second = transfer("key-1", "30").expectBody(String.class).returnResult().getResponseBody();

        assertThat(first).contains("transferId", "transferredAt");
        assertThat(second).isEqualTo(first);
        assertThat(onHand("SEOUL-1")).isEqualTo(70);
    }

    @Test
    void 재고가_모자라면_409로_응답하고_아무것도_바꾸지_않는다() {
        transfer("key-1", "101").expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.onHand").isEqualTo(100);

        assertThat(onHand("SEOUL-1")).isEqualTo(100);
        assertThat(count("stock_transfer")).isZero();
    }

    @Test
    void 소수_수량을_거절하는_설정이_9장에도_적용된다() {
        transfer("key-1", "1.5").expectStatus().isBadRequest();
    }

    @Test
    void local에서는_고정_요율로_견적을_내고_저장한다() {
        quote("BUSAN-1").expectStatus().isCreated()
                .expectBody().jsonPath("$.totalWon").isEqualTo(1500);

        assertThat(jdbcTemplate.queryForObject("SELECT total_won FROM freight_quote", Long.class)).isEqualTo(1500);
    }

    @Test
    void 새로_만든_API의_잘못된_요청도_5장의_오류_형식으로_응답한다() {
        quote("SEOUL-1").expectStatus().isBadRequest()
                .expectBody().jsonPath("$.type").isEqualTo("/problems/invalid-request");
        quote("busan").expectStatus().isBadRequest()
                .expectBody().jsonPath("$.errors[0].field").isEqualTo("toWarehouseId");
    }

    private RestTestClient.ResponseSpec transfer(String key, String quantity) {
        return client.post().uri("/stock-transfers")
                .header("Idempotency-Key", key)
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"fromWarehouseId": "SEOUL-1", "toWarehouseId": "BUSAN-1", "sku": "KB-87", "quantity": %s}
                        """.formatted(quantity))
                .exchange();
    }

    private RestTestClient.ResponseSpec quote(String to) {
        return client.post().uri("/freight-quotes")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"fromWarehouseId": "SEOUL-1", "toWarehouseId": "%s", "quantity": 10}
                        """.formatted(to))
                .exchange();
    }

    private long onHand(String warehouseId) {
        return jdbcTemplate.queryForObject(
                "SELECT on_hand FROM stock WHERE warehouse_id = ? AND sku = 'KB-87'", Long.class, warehouseId);
    }

    private long count(String table) {
        return jdbcTemplate.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
    }
}
