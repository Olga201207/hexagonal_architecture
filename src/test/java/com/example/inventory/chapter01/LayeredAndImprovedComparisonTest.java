package com.example.inventory.chapter01;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

/** 같은 요청을 두 구현에 보내 전후를 비교한다. 두 구현은 테이블을 따로 쓴다. */
@Tag("integration")
@SpringBootTest
@ActiveProfiles("chapter01")
@AutoConfigureMockMvc
class LayeredAndImprovedComparisonTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void setUp() {
        for (String version : List.of("layered", "improved")) {
            jdbc.update("delete from " + version + "_stock");
            insert(version, "SEOUL-1", 3);
            insert(version, "BUSAN-1", 0);
        }
    }

    @Test
    void 계층형은_보유_수량보다_많은_폐기를_받아들여_음수가_저장된다() {
        assertThat(writeOff("layered", 5)).hasStatus(HttpStatus.NO_CONTENT);

        assertThat(onHand("layered", "SEOUL-1")).isEqualTo(-2);
        // 품절 판단을 컨트롤러가 따로 하고 있어, 팔 수 없는 재고가 "품절 아님"으로 나간다.
        assertThat(mvc.get().uri("/layered/stocks/SEOUL-1/SKU-1")).bodyJson()
                .extractingPath("$.soldOut").isEqualTo(false);
    }

    @Test
    void 개선판은_같은_폐기를_409로_거절하고_수량을_지킨다() {
        assertThat(writeOff("improved", 5)).hasStatus(HttpStatus.CONFLICT);

        assertThat(onHand("improved", "SEOUL-1")).isEqualTo(3);
    }

    @ParameterizedTest
    @ValueSource(strings = {"layered", "improved"})
    void 보유_수량_안에서는_두_구현의_결과가_같다(String version) {
        assertThat(transfer(version, "BUSAN-1", 2)).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(post(version, "stock-receipts", """
                {"warehouseId": "BUSAN-1", "sku": "SKU-1", "quantity": 4}
                """)).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(writeOff(version, 1)).hasStatus(HttpStatus.NO_CONTENT);

        assertThat(onHand(version, "BUSAN-1")).isEqualTo(6);
        assertThat(mvc.get().uri("/" + version + "/stocks/SEOUL-1/SKU-1")).bodyJson().isStrictlyEqualTo("""
                {"warehouseId": "SEOUL-1", "sku": "SKU-1", "onHand": 0, "soldOut": true}
                """);
    }

    @ParameterizedTest
    @ValueSource(strings = {"layered", "improved"})
    void 이동은_두_구현_모두_재고_부족을_거절한다(String version) {
        assertThat(transfer(version, "BUSAN-1", 5)).hasStatus(HttpStatus.CONFLICT);

        assertThat(onHand(version, "SEOUL-1")).isEqualTo(3);
        assertThat(onHand(version, "BUSAN-1")).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"layered", "improved"})
    void 없는_재고는_404이고_잘못된_요청은_400이다(String version) {
        assertThat(transfer(version, "NOWHERE", 1)).hasStatus(HttpStatus.NOT_FOUND);
        assertThat(transfer(version, "SEOUL-1", 1)).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(writeOff(version, 0)).hasStatus(HttpStatus.BAD_REQUEST);
    }

    private MvcTestResult transfer(String version, String to, long quantity) {
        return post(version, "stock-transfers", """
                {"fromWarehouseId": "SEOUL-1", "toWarehouseId": "%s", "sku": "SKU-1", "quantity": %d}
                """.formatted(to, quantity));
    }

    private MvcTestResult writeOff(String version, long quantity) {
        return post(version, "stock-write-offs", """
                {"warehouseId": "SEOUL-1", "sku": "SKU-1", "quantity": %d}
                """.formatted(quantity));
    }

    private MvcTestResult post(String version, String path, String body) {
        return mvc.post().uri("/" + version + "/" + path)
                .contentType(MediaType.APPLICATION_JSON).content(body).exchange();
    }

    private void insert(String version, String warehouseId, long onHand) {
        jdbc.update("insert into " + version + "_stock (warehouse_id, sku, on_hand, version) values (?, 'SKU-1', ?, 0)",
                warehouseId, onHand);
    }

    private long onHand(String version, String warehouseId) {
        return jdbc.queryForObject(
                "select on_hand from " + version + "_stock where warehouse_id = ?", Long.class, warehouseId);
    }
}
