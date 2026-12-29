package com.example.inventory.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import com.example.inventory.application.port.in.GetStockQuery;
import com.example.inventory.domain.Quantity;
import com.example.inventory.domain.Sku;
import com.example.inventory.domain.StockNotFoundException;
import com.example.inventory.domain.WarehouseId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(GetStockController.class)
class GetStockControllerTest {

    private static final WarehouseId SEOUL = new WarehouseId("SEOUL-1");
    private static final Sku SKU = new Sku("SKU-1");

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private GetStockQuery getStockQuery;

    @Test
    void 창고의_재고_수량을_반환한다() {
        given(getStockQuery.getQuantity(SEOUL, SKU)).willReturn(new Quantity(100));

        assertThat(mvc.get().uri("/warehouses/SEOUL-1/stocks/SKU-1"))
                .hasStatusOk()
                .bodyJson()
                .isStrictlyEqualTo("""
                        {"warehouseId": "SEOUL-1", "sku": "SKU-1", "quantity": 100}
                        """);
    }

    @Test
    void 창고에_재고가_없으면_404를_반환한다() {
        given(getStockQuery.getQuantity(SEOUL, SKU)).willThrow(new StockNotFoundException(SEOUL, SKU));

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
