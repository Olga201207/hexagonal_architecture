package com.example.inventory.chapter07.application.service;

import static com.example.inventory.chapter07.support.CountedStockFixture.KEYBOARD;
import static com.example.inventory.chapter07.support.CountedStockFixture.SEOUL;
import static com.example.inventory.chapter07.support.CountedStockFixture.stock;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.StockNotFoundException;
import com.example.inventory.chapter07.application.port.in.ApplyStockCountCommand;
import com.example.inventory.chapter07.application.port.in.ApplyStockCountResult;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** 페이크 방식. 저장소에 무엇이 남았는지를 본다. 어떤 포트 메서드를 불렀는지는 보지 않는다. */
class StockCountWithFakeTest {

    private static final Sku MOUSE = new Sku("MS-01");
    private static final Sku UNKNOWN = new Sku("NEW-99");

    ServiceFactory factory = OneByOneStockCountService::new;

    private final InMemoryCountedStocks stocks = new InMemoryCountedStocks();

    @Test
    void 차이가_작으면_센_수량으로_고친다() {
        stocks.save(stock().onHand(100).build());

        ApplyStockCountResult result = count(Map.of(KEYBOARD, 95L));

        assertThat(result).isEqualTo(new ApplyStockCountResult(List.of(KEYBOARD), List.of()));
        assertThat(onHand(KEYBOARD)).isEqualTo(95);
    }

    @Test
    void 차이가_큰_SKU는_그대로_두고_나머지만_고친다() {
        stocks.save(stock().onHand(100).build());
        stocks.save(stock().sku(MOUSE).onHand(50).build());

        ApplyStockCountResult result = count(Map.of(KEYBOARD, 95L, MOUSE, 10L));

        assertThat(result).isEqualTo(new ApplyStockCountResult(List.of(KEYBOARD), List.of(MOUSE)));
        assertThat(onHand(KEYBOARD)).isEqualTo(95);
        assertThat(onHand(MOUSE)).isEqualTo(50);
    }

    @Test
    void 취급하지_않는_SKU가_섞이면_아무것도_고치지_않는다() {
        stocks.save(stock().onHand(100).build());

        assertThatThrownBy(() -> count(Map.of(KEYBOARD, 95L, UNKNOWN, 1L)))
                .isInstanceOfSatisfying(StockNotFoundException.class,
                        e -> assertThat(e.stockId()).isEqualTo(new StockId(SEOUL, UNKNOWN)));

        assertThat(onHand(KEYBOARD)).isEqualTo(100);
    }

    private ApplyStockCountResult count(Map<Sku, Long> counted) {
        return factory.create(stocks, stocks).apply(command(counted));
    }

    private long onHand(Sku sku) {
        return stocks.onHand(new StockId(SEOUL, sku));
    }

    static ApplyStockCountCommand command(Map<Sku, Long> counted) {
        return new ApplyStockCountCommand(SEOUL, counted.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> new Quantity(e.getValue()))));
    }
}
