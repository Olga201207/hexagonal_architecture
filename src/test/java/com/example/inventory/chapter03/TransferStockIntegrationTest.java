package com.example.inventory.chapter03;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.inventory.chapter03.application.port.out.LoadStockPort;
import com.example.inventory.chapter03.application.port.out.SaveStockPort;
import com.example.inventory.chapter03.domain.Quantity;
import com.example.inventory.chapter03.domain.Sku;
import com.example.inventory.chapter03.domain.Stock;
import com.example.inventory.chapter03.domain.WarehouseId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** package-private 구현체를 스프링이 공개 포트에 연결하는지 요청부터 DB까지 확인한다. */
@Tag("integration")
@SpringBootTest
@ActiveProfiles("chapter03")
@AutoConfigureMockMvc
class TransferStockIntegrationTest {

    private static final Sku SKU = new Sku("KEYBOARD-01");
    private static final WarehouseId SEOUL = new WarehouseId(1);
    private static final WarehouseId BUSAN = new WarehouseId(2);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LoadStockPort loadStockPort;

    @Autowired
    private SaveStockPort saveStockPort;

    @BeforeEach
    void setUp() {
        saveStockPort.save(new Stock(SEOUL, SKU, new Quantity(10)));
        saveStockPort.save(new Stock(BUSAN, SKU, new Quantity(3)));
    }

    @Test
    void 재고를_옮기면_두_창고의_수량이_DB에_반영된다() throws Exception {
        request("""
                {"sku": "KEYBOARD-01", "fromWarehouseId": 1, "toWarehouseId": 2, "quantity": 4}
                """).andExpect(status().isNoContent());

        assertOnHand(6, 7);
    }

    @Test
    void 재고가_부족하면_409이고_수량은_그대로다() throws Exception {
        request("""
                {"sku": "KEYBOARD-01", "fromWarehouseId": 1, "toWarehouseId": 2, "quantity": 11}
                """).andExpect(status().isConflict());

        assertOnHand(10, 3);
    }

    @Test
    void 출발_창고에_없는_상품이면_404다() throws Exception {
        request("""
                {"sku": "UNKNOWN", "fromWarehouseId": 1, "toWarehouseId": 2, "quantity": 1}
                """).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "{\"sku\": \"KEYBOARD-01\", \"fromWarehouseId\": 1, \"toWarehouseId\": 1, \"quantity\": 1}",
        "{\"sku\": \"KEYBOARD-01\", \"fromWarehouseId\": 1, \"toWarehouseId\": 2, \"quantity\": 0}",
        "{\"sku\": \"KEYBOARD-01\", \"fromWarehouseId\": 1, \"toWarehouseId\": 2, \"quantity\": -1}",
        "{\"sku\": \" \", \"fromWarehouseId\": 1, \"toWarehouseId\": 2, \"quantity\": 1}",
        "{\"sku\": \"KEYBOARD-01\", \"fromWarehouseId\": 1}"
    })
    void 잘못된_요청이면_400이다(String body) throws Exception {
        request(body).andExpect(status().isBadRequest());

        assertOnHand(10, 3);
    }

    private ResultActions request(String body) throws Exception {
        return mockMvc.perform(post("/api/stock-transfers").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private void assertOnHand(long seoul, long busan) {
        assertThat(loadStockPort.load(SEOUL, SKU).orElseThrow().onHand()).isEqualTo(new Quantity(seoul));
        assertThat(loadStockPort.load(BUSAN, SKU).orElseThrow().onHand()).isEqualTo(new Quantity(busan));
    }
}
