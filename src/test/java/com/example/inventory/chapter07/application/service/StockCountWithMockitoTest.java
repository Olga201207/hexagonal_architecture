package com.example.inventory.chapter07.application.service;

import static com.example.inventory.chapter07.support.CountedStockFixture.KEYBOARD;
import static com.example.inventory.chapter07.support.CountedStockFixture.SEOUL;
import static com.example.inventory.chapter07.support.CountedStockFixture.stock;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static com.example.inventory.chapter07.application.service.StockCountWithFakeTest.command;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.StockNotFoundException;
import com.example.inventory.chapter07.application.port.in.ApplyStockCountResult;
import com.example.inventory.chapter07.application.port.out.LoadCountedStockPort;
import com.example.inventory.chapter07.application.port.out.SaveCountedStockPort;
import com.example.inventory.chapter07.domain.CountedStock;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Mockito 방식. {@link StockCountWithFakeTest}와 같은 규칙을 포트 호출로 확인한다. 어떤 메서드를 부르는지 미리 알아야 쓸 수 있다. */
class StockCountWithMockitoTest {

    private static final Sku MOUSE = new Sku("MS-01");
    private static final Sku UNKNOWN = new Sku("NEW-99");

    ServiceFactory factory = OneByOneStockCountService::new;

    private final LoadCountedStockPort loadPort = mock();
    private final SaveCountedStockPort savePort = mock();

    @Test
    void 차이가_작으면_센_수량으로_고친다() {
        CountedStock keyboard = stored(stock().onHand(100).build());

        ApplyStockCountResult result = count(Map.of(KEYBOARD, 95L));

        assertThat(result).isEqualTo(new ApplyStockCountResult(List.of(KEYBOARD), List.of()));
        assertThat(keyboard.onHand()).isEqualTo(new Quantity(95));
        then(savePort).should().save(keyboard);
    }

    @Test
    void 차이가_큰_SKU는_그대로_두고_나머지만_고친다() {
        CountedStock keyboard = stored(stock().onHand(100).build());
        CountedStock mouse = stored(stock().sku(MOUSE).onHand(50).build());

        ApplyStockCountResult result = count(Map.of(KEYBOARD, 95L, MOUSE, 10L));

        assertThat(result).isEqualTo(new ApplyStockCountResult(List.of(KEYBOARD), List.of(MOUSE)));
        then(savePort).should().save(keyboard);
        then(savePort).should(never()).save(mouse);
    }

    @Test
    void 취급하지_않는_SKU가_섞이면_아무것도_고치지_않는다() {
        stored(stock().onHand(100).build());

        assertThatThrownBy(() -> count(Map.of(KEYBOARD, 95L, UNKNOWN, 1L)))
                .isInstanceOfSatisfying(StockNotFoundException.class,
                        e -> assertThat(e.stockId()).isEqualTo(new StockId(SEOUL, UNKNOWN)));

        then(savePort).should(never()).save(any());
    }

    private CountedStock stored(CountedStock stock) {
        given(loadPort.findByIdForUpdate(stock.id())).willReturn(Optional.of(stock));
        return stock;
    }

    private ApplyStockCountResult count(Map<Sku, Long> counted) {
        return factory.create(loadPort, savePort).apply(command(counted));
    }
}
