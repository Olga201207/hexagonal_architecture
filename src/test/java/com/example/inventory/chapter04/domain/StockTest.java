package com.example.inventory.chapter04.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StockTest {

    private static final StockId ID = new StockId(new WarehouseId("ICN-01"), new Sku("KEYBOARD-87"));

    @Test
    @DisplayName("보유 수량 전부를 내보낼 수 있다")
    void shipsEverythingOnHand() {
        Stock stock = Stock.restore(ID, new Quantity(10));

        stock.ship(new Quantity(10));

        assertThat(stock.onHand()).isEqualTo(Quantity.ZERO);
    }

    @Test
    @DisplayName("보유 수량보다 하나라도 많으면 거절하고 수량을 바꾸지 않는다")
    void rejectsOneMoreThanOnHand() {
        Stock stock = Stock.restore(ID, new Quantity(10));

        InsufficientStockException thrown = catchThrowableOfType(
                InsufficientStockException.class, () -> stock.ship(new Quantity(11)));

        assertThat(thrown.stockId()).isEqualTo(ID);
        assertThat(thrown.requested()).isEqualTo(new Quantity(11));
        assertThat(thrown.onHand()).isEqualTo(new Quantity(10));
        assertThat(stock.onHand()).isEqualTo(new Quantity(10));
    }

    @Test
    @DisplayName("받은 만큼 늘어난다")
    void receives() {
        Stock stock = Stock.restore(ID, Quantity.ZERO);

        stock.receive(new Quantity(3));

        assertThat(stock.onHand()).isEqualTo(new Quantity(3));
    }

    @Test
    @DisplayName("표현할 수 있는 범위를 넘으면 음수로 돌아가지 않고 실패한다")
    void failsOnOverflow() {
        Stock stock = Stock.restore(ID, new Quantity(Long.MAX_VALUE));

        assertThatThrownBy(() -> stock.receive(new Quantity(1))).isInstanceOf(ArithmeticException.class);
        assertThat(stock.onHand()).isEqualTo(new Quantity(Long.MAX_VALUE));
    }
}
