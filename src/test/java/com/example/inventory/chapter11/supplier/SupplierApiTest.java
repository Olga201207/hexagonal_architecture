package com.example.inventory.chapter11.supplier;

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

@Tag("integration")
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("chapter11")
class SupplierApiTest {

    private static final String HANBIT = """
            {"code": "SUP-1", "businessNumber": "1234567890", "name": "한빛상사", "orderEmail": "order@hanbit.example"}
            """;

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DELETE FROM supplier");
    }

    @Test
    void 등록하고_수정한다() {
        assertThat(register(HANBIT)).hasStatus(HttpStatus.CREATED);

        assertThat(update("SUP-1", """
                {"name": "한빛유통", "orderEmail": "new@hanbit.example"}
                """)).hasStatus(HttpStatus.NO_CONTENT);

        assertThat(jdbcTemplate.queryForMap("SELECT * FROM supplier WHERE code = 'SUP-1'"))
                .containsEntry("BUSINESS_NUMBER", "1234567890")
                .containsEntry("NAME", "한빛유통")
                .containsEntry("ORDER_EMAIL", "new@hanbit.example");
    }

    @Test
    void 이미_있는_코드로_등록하면_409이고_기존_정보를_덮어쓰지_않는다() {
        register(HANBIT);

        assertThat(register("""
                {"code": "SUP-1", "businessNumber": "9999999999", "name": "다른회사", "orderEmail": "a@other.example"}
                """)).hasStatus(HttpStatus.CONFLICT);

        assertThat(jdbcTemplate.queryForObject("SELECT name FROM supplier WHERE code = 'SUP-1'", String.class))
                .isEqualTo("한빛상사");
    }

    @Test
    void 없는_공급사를_수정하면_404다() {
        assertThat(update("SUP-9", """
                {"name": "한빛유통", "orderEmail": "new@hanbit.example"}
                """)).hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void 사업자등록번호_없이_등록하면_400이다() {
        assertThat(register("""
                {"code": "SUP-1", "name": "한빛상사", "orderEmail": "order@hanbit.example"}
                """)).hasStatus(HttpStatus.BAD_REQUEST);
    }

    private MvcTestResult register(String body) {
        return mvc.post().uri("/suppliers").contentType(MediaType.APPLICATION_JSON).content(body).exchange();
    }

    private MvcTestResult update(String code, String body) {
        return mvc.put().uri("/suppliers/{code}", code)
                .contentType(MediaType.APPLICATION_JSON).content(body).exchange();
    }
}
