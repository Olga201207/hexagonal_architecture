package com.example.inventory.chapter09.plain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter09.freight.application.port.in.QuoteFreightCommand;
import com.example.inventory.chapter09.freight.domain.FreightQuote;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class PlainJavaFreightQuoteTest {

    @Test
    void 스프링_없이_조립해도_같은_유스케이스가_동작한다() {
        Instant now = Instant.parse("2026-01-02T03:04:05Z");
        List<FreightQuote> saved = new ArrayList<>();

        FreightQuote quote = PlainJavaFreightQuote.assemble(saved::add, Clock.fixed(now, ZoneOffset.UTC))
                .quote(new QuoteFreightCommand(
                        new WarehouseId("SEOUL-1"), new WarehouseId("BUSAN-1"), new Quantity(10)));

        assertThat(quote.totalWon()).isEqualTo(1500);
        assertThat(quote.quotedAt()).isEqualTo(now);
        assertThat(saved).containsExactly(quote);
    }
}
