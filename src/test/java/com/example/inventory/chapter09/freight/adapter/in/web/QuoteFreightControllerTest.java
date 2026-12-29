package com.example.inventory.chapter09.freight.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import com.example.inventory.chapter09.configuration.WebModuleConfiguration;
import com.example.inventory.chapter04.application.port.in.GetStockLevelQuery;
import com.example.inventory.chapter04.application.port.in.TransferStockUseCase;
import com.example.inventory.chapter09.freight.application.port.in.FreightRateUnavailableException;
import com.example.inventory.chapter09.freight.application.port.in.QuoteFreightUseCase;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** 웹만 띄우는 테스트. 5장의 공통 예외 핸들러와 함께 있을 때의 우선순위를 보려고 웹 모듈도 불러온다. */
@Tag("integration")
@WebMvcTest(QuoteFreightController.class)
@Import(WebModuleConfiguration.class)
@ActiveProfiles("chapter09")
class QuoteFreightControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private QuoteFreightUseCase quoteFreightUseCase;

    @MockitoBean
    private TransferStockUseCase transferStockUseCase;

    @MockitoBean
    private GetStockLevelQuery getStockLevelQuery;

    @Test
    void 요율을_가져오지_못하면_500이_아니라_503으로_응답한다() {
        given(quoteFreightUseCase.quote(any()))
                .willThrow(new FreightRateUnavailableException("내부 주소가 담긴 메시지", null));

        assertThat(mvc.post().uri("/freight-quotes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"fromWarehouseId": "SEOUL-1", "toWarehouseId": "BUSAN-1", "quantity": 10}
                        """))
                .hasStatus(503)
                .bodyText()
                .contains("/problems/freight-rate-unavailable")
                .doesNotContain("내부 주소");
    }
}
