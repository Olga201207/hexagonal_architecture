package com.example.inventory.chapter10;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter10.replenishment.application.port.in.ReceiveReplenishmentUseCase;
import com.example.inventory.chapter10.replenishment.domain.ReplenishmentAlreadyReceivedException;
import com.example.inventory.chapter10.replenishment.domain.ReplenishmentOrderId;
import com.example.inventory.chapter10.stock.application.port.in.ShipStockUseCase;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** 의존 방향을 끊은 뒤에도 두 기능이 이어져 동작하는지 확인한다. */
@Tag("integration")
@SpringBootTest
@ActiveProfiles("chapter10")
class ReplenishmentFlowTest {

    private static final StockId KEYBOARD_IN_SEOUL = new StockId(new WarehouseId("SEOUL-1"), new Sku("KEYBOARD"));

    @Autowired
    private ShipStockUseCase shipStock;

    @Autowired
    private ReceiveReplenishmentUseCase receiveReplenishment;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void 재고는_30개이고_재주문점은_10개다() {
        jdbc.update("DELETE FROM replenishment_order");
        jdbc.update("DELETE FROM stock");
        jdbc.update("""
                INSERT INTO stock (version, warehouse_id, sku, on_hand, reorder_point)
                VALUES (0, 'SEOUL-1', 'KEYBOARD', 30, 10)
                """);
    }

    @Test
    void 재고가_재주문점보다_많으면_발주하지_않는다() {
        shipStock.ship(KEYBOARD_IN_SEOUL, new Quantity(19));

        assertThat(orderQuantities()).isEmpty();
    }

    @Test
    void 재고가_재주문점까지_내려가면_두_배까지_채울_만큼_발주한다() {
        shipStock.ship(KEYBOARD_IN_SEOUL, new Quantity(20));

        assertThat(orderQuantities()).containsExactly(10L);
    }

    @Test
    void 아직_입고하지_않은_발주가_있으면_다시_발주하지_않는다() {
        shipStock.ship(KEYBOARD_IN_SEOUL, new Quantity(20));
        shipStock.ship(KEYBOARD_IN_SEOUL, new Quantity(5));

        assertThat(orderQuantities()).containsExactly(10L);
    }

    @Test
    void 발주를_입고하면_재고가_늘고_같은_발주는_다시_입고할_수_없다() {
        shipStock.ship(KEYBOARD_IN_SEOUL, new Quantity(23));
        var orderId = new ReplenishmentOrderId(
                jdbc.queryForObject("SELECT id FROM replenishment_order", UUID.class));

        receiveReplenishment.receive(orderId);

        assertThat(onHand()).isEqualTo(20);
        assertThatThrownBy(() -> receiveReplenishment.receive(orderId))
                .isInstanceOf(ReplenishmentAlreadyReceivedException.class);
        assertThat(onHand()).isEqualTo(20);
    }

    private List<Long> orderQuantities() {
        return jdbc.queryForList("SELECT quantity FROM replenishment_order", Long.class);
    }

    private long onHand() {
        return jdbc.queryForObject("SELECT on_hand FROM stock", Long.class);
    }
}
