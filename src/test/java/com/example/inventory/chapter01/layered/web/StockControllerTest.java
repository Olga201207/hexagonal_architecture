package com.example.inventory.chapter01.layered.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;

import com.example.inventory.chapter01.layered.persistence.StockEntityRepository;
import com.example.inventory.chapter01.layered.service.StockService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** 문제 재현 2. 이동 요청은 리포지토리를 쓰지 않지만, 대역이 없으면 컨트롤러를 만들 수 없다. */
@Tag("integration")
@WebMvcTest(StockController.class)
@ActiveProfiles("chapter01")
class StockControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private StockService stockService;

    @MockitoBean
    private StockEntityRepository stockRepository;

    @Test
    void 이동_요청의_값을_서비스에_넘긴다() {
        assertThat(mvc.post().uri("/layered/stock-transfers").contentType(MediaType.APPLICATION_JSON).content("""
                {"fromWarehouseId": "SEOUL-1", "toWarehouseId": "BUSAN-1", "sku": "SKU-1", "quantity": 2}
                """)).hasStatus(HttpStatus.NO_CONTENT);

        then(stockService).should().transfer("SEOUL-1", "BUSAN-1", "SKU-1", 2);
    }

    @Test
    void 리포지토리_대역을_빼면_컨트롤러를_만들지_못한다() {
        new ApplicationContextRunner()
                .withBean(StockService.class, () -> mock())
                .withBean(StockController.class)
                .run(context -> assertThat(context).getFailure()
                        .hasRootCauseInstanceOf(NoSuchBeanDefinitionException.class)
                        .hasMessageContaining("StockEntityRepository"));
    }
}
