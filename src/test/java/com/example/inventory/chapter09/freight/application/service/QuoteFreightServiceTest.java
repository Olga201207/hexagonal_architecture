package com.example.inventory.chapter09.freight.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.inventory.chapter04.application.port.in.InvalidCommandException;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter09.freight.application.port.in.FreightRateUnavailableException;
import com.example.inventory.chapter09.freight.application.port.in.QuoteFreightCommand;
import com.example.inventory.chapter09.freight.domain.FreightQuote;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class QuoteFreightServiceTest {

    private static final WarehouseId SEOUL = new WarehouseId("SEOUL-1");
    private static final WarehouseId BUSAN = new WarehouseId("BUSAN-1");

    @Test
    void 요율을_가져오지_못하면_견적을_저장하지_않는다() {
        List<FreightQuote> saved = new ArrayList<>();
        QuoteFreightService service = new QuoteFreightService((from, to) -> {
            throw new FreightRateUnavailableException("응답 없음", null);
        }, saved::add, Clock.systemUTC());

        assertThatThrownBy(() -> service.quote(new QuoteFreightCommand(SEOUL, BUSAN, new Quantity(1))))
                .isInstanceOf(FreightRateUnavailableException.class);
        assertThat(saved).isEmpty();
    }

    @Test
    void 같은_창고나_수량_0으로는_견적을_요청할_수_없다() {
        assertThatThrownBy(() -> new QuoteFreightCommand(SEOUL, SEOUL, new Quantity(1)))
                .isInstanceOf(InvalidCommandException.class);
        assertThatThrownBy(() -> new QuoteFreightCommand(SEOUL, BUSAN, Quantity.ZERO))
                .isInstanceOf(InvalidCommandException.class);
    }
}
