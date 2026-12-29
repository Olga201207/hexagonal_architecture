package com.example.inventory.chapter11.adjustmentreason;

import static org.assertj.core.api.Assertions.assertThat;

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

/** 규칙이 없는 동안 두 구현은 똑같이 움직인다. 규칙이 생기면 갈린다. */
@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("chapter11")
class AdjustmentReasonApiTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM adjustment_reason");
        jdbcTemplate.update("INSERT INTO adjustment_reason (code, label) VALUES ('COUNT_DIFF', '실사 차이')");
    }

    @ParameterizedTest
    @ValueSource(strings = {"noservice", "withservice"})
    void 사유를_만들고_고치고_지운다(String version) {
        assertThat(put(version, "DAMAGED", "파손")).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(put(version, "DAMAGED", "운송 중 파손")).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(mvc.get().uri("/{version}/adjustment-reasons", version)).bodyJson().isStrictlyEqualTo("""
                [{"code": "COUNT_DIFF", "label": "실사 차이"}, {"code": "DAMAGED", "label": "운송 중 파손"}]
                """);

        assertThat(delete(version, "DAMAGED")).hasStatus(HttpStatus.NO_CONTENT);
        assertThat(countOf("DAMAGED")).isZero();
    }

    @ParameterizedTest
    @ValueSource(strings = {"noservice", "withservice"})
    void 없는_사유를_지워도_204다(String version) {
        assertThat(delete(version, "UNKNOWN")).hasStatus(HttpStatus.NO_CONTENT);
    }

    @ParameterizedTest
    @ValueSource(strings = {"noservice", "withservice"})
    void 형식이_틀린_입력은_400이다(String version) {
        assertThat(put(version, "damaged", "파손")).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(put(version, "DAMAGED", " ")).hasStatus(HttpStatus.BAD_REQUEST);
    }

    @Test
    void 서비스가_없으면_실사가_쓰는_사유도_지워진다() {
        assertThat(delete("noservice", "COUNT_DIFF")).hasStatus(HttpStatus.NO_CONTENT);

        assertThat(countOf("COUNT_DIFF")).isZero();
    }

    @Test
    void 규칙을_더한_쪽은_실사가_쓰는_사유를_지우지_않는다() {
        assertThat(delete("withservice", "COUNT_DIFF")).hasStatus(HttpStatus.CONFLICT);

        assertThat(countOf("COUNT_DIFF")).isOne();
    }

    private MvcTestResult put(String version, String code, String label) {
        return mvc.put().uri("/{version}/adjustment-reasons/{code}", version, code)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"label\": \"" + label + "\"}")
                .exchange();
    }

    private MvcTestResult delete(String version, String code) {
        return mvc.delete().uri("/{version}/adjustment-reasons/{code}", version, code).exchange();
    }

    private int countOf(String code) {
        return jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM adjustment_reason WHERE code = ?", Integer.class, code);
    }
}
