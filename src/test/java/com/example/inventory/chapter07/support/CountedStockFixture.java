package com.example.inventory.chapter07.support;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter07.domain.CountedStock;

/**
 * 테스트용 재고를 만든다. 테스트가 관심 있는 값만 적고 나머지는 기본값을 쓴다.
 * 생성 방법이 바뀌어도 고칠 곳은 여기 하나다.
 */
public final class CountedStockFixture {

    public static final WarehouseId SEOUL = new WarehouseId("SEOUL-1");
    public static final Sku KEYBOARD = new Sku("KB-87");

    private Sku sku = KEYBOARD;
    private long onHand = 100;

    private CountedStockFixture() {
    }

    public static CountedStockFixture stock() {
        return new CountedStockFixture();
    }

    public CountedStockFixture sku(Sku sku) {
        this.sku = sku;
        return this;
    }

    public CountedStockFixture onHand(long onHand) {
        this.onHand = onHand;
        return this;
    }

    public CountedStock build() {
        return CountedStock.restore(new StockId(SEOUL, sku), new Quantity(onHand));
    }
}
