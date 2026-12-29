package com.example.inventory.chapter08;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedClass;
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

/** 전략이 달라도 밖에서 보이는 동작은 같다. 같은 테스트를 네 전략에 돌린다. */
@Tag("integration")
@ParameterizedClass(name = "{0}")
@ValueSource(strings = {"nomapping", "twoway", "full", "oneway"})
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("chapter08")
class UpdateWarehouseContractTest {

    private final String strategy;

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    UpdateWarehouseContractTest(String strategy) {
        this.strategy = strategy;
    }

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("UPDATE warehouse SET name = '서울 센터', alias = NULL WHERE id = 'SEOUL-1'");
    }

    @Test
    void 창고_정보를_바꾸고_바뀐_창고를_응답한다() {
        assertThat(put("SEOUL-1", """
                {"name": "서울 제2센터", "alias": "본점"}
                """))
                .hasStatusOk()
                .bodyJson()
                .isStrictlyEqualTo("""
                        {"code": "SEOUL-1", "name": "서울 제2센터", "alias": "본점",
                         "closed": false, "zones": ["A", "B"]}
                        """);

        assertThat(nameOf("SEOUL-1")).isEqualTo("서울 제2센터");
        assertThat(aliasOf("SEOUL-1")).isEqualTo("본점");
    }

    @Test
    void 별칭을_보내지_않으면_지운다() {
        jdbcTemplate.update("UPDATE warehouse SET alias = '본점' WHERE id = 'SEOUL-1'");

        assertThat(put("SEOUL-1", """
                {"name": "서울 센터"}
                """)).hasStatusOk();

        assertThat(aliasOf("SEOUL-1")).isNull();
    }

    @Test
    void 폐쇄된_창고는_바꿀_수_없다() {
        assertThat(put("OLD-1", """
                {"name": "새 이름"}
                """)).hasStatus(HttpStatus.CONFLICT);

        assertThat(nameOf("OLD-1")).isEqualTo("옛 센터");
    }

    @Test
    void 없는_창고는_404로_응답한다() {
        assertThat(put("BUSAN-1", """
                {"name": "부산 센터"}
                """)).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void 형식이_틀린_입력은_400으로_응답한다() {
        assertThat(put("SEOUL-1", """
                {"name": " "}
                """)).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(put("SEOUL-1", """
                {"name": "서울 센터", "alias": " "}
                """)).hasStatus(HttpStatus.BAD_REQUEST);
        assertThat(put("seoul", """
                {"name": "서울 센터"}
                """)).hasStatus(HttpStatus.BAD_REQUEST);
    }

    private MvcTestResult put(String code, String body) {
        return mvc.put().uri("/{strategy}/warehouses/{code}", strategy, code)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
                .exchange();
    }

    private String nameOf(String code) {
        return jdbcTemplate.queryForObject("SELECT name FROM warehouse WHERE id = ?", String.class, code);
    }

    private String aliasOf(String code) {
        return jdbcTemplate.queryForObject("SELECT alias FROM warehouse WHERE id = ?", String.class, code);
    }
}
