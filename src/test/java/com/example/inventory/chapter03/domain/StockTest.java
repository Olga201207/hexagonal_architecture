package com.example.inventory.chapter03.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class StockTest {

    private static final Sku SKU = new Sku("KEYBOARD-01");

    private final Stock seoul = new Stock(new WarehouseId(1), SKU, new Quantity(10));
    private final Stock busan = new Stock(new WarehouseId(2), SKU, new Quantity(3));

    @Test
    void 옮긴_수량만큼_출발_창고는_줄고_도착_창고는_는다() {
        seoul.transferTo(busan, new Quantity(4));

        assertThat(seoul.onHand()).isEqualTo(new Quantity(6));
        assertThat(busan.onHand()).isEqualTo(new Quantity(7));
    }

    @Test
    void 보유한_수량을_전부_옮길_수_있다() {
        seoul.transferTo(busan, new Quantity(10));

        assertThat(seoul.onHand()).isEqualTo(Quantity.ZERO);
    }

    @Test
    void 재고가_부족하면_두_창고_모두_바뀌지_않는다() {
        assertThatThrownBy(() -> seoul.transferTo(busan, new Quantity(11)))
                .isInstanceOf(InsufficientStockException.class);

        assertThat(seoul.onHand()).isEqualTo(new Quantity(10));
        assertThat(busan.onHand()).isEqualTo(new Quantity(3));
    }

    @Test
    void 다른_SKU나_같은_창고로는_옮길_수_없다() {
        Stock otherSku = Stock.empty(new WarehouseId(2), new Sku("MOUSE-01"));

        assertThatThrownBy(() -> seoul.transferTo(otherSku, new Quantity(1)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> seoul.transferTo(seoul, new Quantity(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
