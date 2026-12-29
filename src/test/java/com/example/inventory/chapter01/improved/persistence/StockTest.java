package com.example.inventory.chapter01.improved.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.inventory.chapter01.shared.InsufficientStockException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** 규칙이 Stock 안에 있어 스프링, DB, 대역 없이 확인한다. */
class StockTest {

    private final Stock stock = new Stock("SEOUL-1", "SKU-1", 3);

    @Test
    void 보유_수량까지_뺄_수_있고_0이면_품절이다() {
        stock.remove(3);

        assertThat(stock.getOnHand()).isZero();
        assertThat(stock.isSoldOut()).isTrue();
    }

    @Test
    void 보유_수량보다_많이_빼면_거절하고_수량은_그대로다() {
        assertThatThrownBy(() -> stock.remove(4)).isInstanceOf(InsufficientStockException.class);

        assertThat(stock.getOnHand()).isEqualTo(3);
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    void 수량이_1보다_작으면_더하지도_빼지도_않는다(long quantity) {
        assertThatThrownBy(() -> stock.remove(quantity)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> stock.receive(quantity)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 음수_재고로는_만들_수_없다() {
        assertThatThrownBy(() -> new Stock("SEOUL-1", "SKU-1", -1)).isInstanceOf(IllegalArgumentException.class);
    }
}
