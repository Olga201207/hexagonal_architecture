package com.example.inventory.chapter01.improved.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.then;

import com.example.inventory.chapter01.improved.service.TransferStockService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

/** 컨트롤러가 서비스만 알아 대역도 하나면 된다. */
@Tag("integration")
@WebMvcTest(TransferStockController.class)
@ActiveProfiles("chapter01")
class TransferStockControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private TransferStockService transferStockService;

    @Test
    void 이동_요청의_값을_서비스에_넘긴다() {
        assertThat(mvc.post().uri("/improved/stock-transfers").contentType(MediaType.APPLICATION_JSON).content("""
                {"fromWarehouseId": "SEOUL-1", "toWarehouseId": "BUSAN-1", "sku": "SKU-1", "quantity": 2}
                """)).hasStatus(HttpStatus.NO_CONTENT);

        then(transferStockService).should().transfer("SEOUL-1", "BUSAN-1", "SKU-1", 2);
    }
}
