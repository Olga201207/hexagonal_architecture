package com.example.inventory.chapter05.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import com.example.inventory.chapter04.application.port.in.GetStockLevelQuery;
import com.example.inventory.chapter04.application.port.in.StockLevel;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.StockNotFoundException;
import com.example.inventory.chapter04.domain.WarehouseId;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@Tag("integration")
@WebMvcTest(GetStockController.class)
@ActiveProfiles("chapter05")
class GetStockControllerTest {

    private static final StockId STOCK_ID = new StockId(new WarehouseId("SEOUL-1"), new Sku("SKU-1"));

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private GetStockLevelQuery getStockLevelQuery;

    @Test
    void 창고의_재고_수량을_반환한다() {
        given(getStockLevelQuery.getStockLevel(STOCK_ID)).willReturn(new StockLevel(STOCK_ID, new Quantity(100)));

        assertThat(mvc.get().uri("/warehouses/SEOUL-1/stocks/SKU-1"))
                .hasStatusOk()
                .bodyJson()
                .isStrictlyEqualTo("""
                        {"warehouseId": "SEOUL-1", "sku": "SKU-1", "onHand": 100}
                        """);
    }

    @Test
    void 창고에_재고가_없으면_404를_반환한다() {
        given(getStockLevelQuery.getStockLevel(STOCK_ID)).willThrow(new StockNotFoundException(STOCK_ID));

        assertThat(mvc.get().uri("/warehouses/SEOUL-1/stocks/SKU-1"))
                .hasStatus(HttpStatus.NOT_FOUND)
                .hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
    }

    @Test
    void 창고_ID_형식이_틀리면_400을_반환한다() {
        assertThat(mvc.get().uri("/warehouses/abc/stocks/SKU-1"))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
    }
}
