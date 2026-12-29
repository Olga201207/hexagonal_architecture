package com.example.inventory.chapter09.plain;

import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter09.freight.adapter.out.rate.FixedFreightRateAdapter;
import com.example.inventory.chapter09.freight.application.port.in.QuoteFreightCommand;
import com.example.inventory.chapter09.freight.application.port.in.QuoteFreightUseCase;
import com.example.inventory.chapter09.freight.application.port.out.SaveFreightQuotePort;
import com.example.inventory.chapter09.freight.application.service.QuoteFreightService;
import com.example.inventory.chapter09.freight.domain.FreightQuote;
import com.example.inventory.chapter09.freight.domain.FreightRate;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

/** 평범한 코드로 조립하는 방식. 스프링 없이 new만으로 운임 견적 유스케이스를 실행한다. */
public final class PlainJavaFreightQuote {

    private PlainJavaFreightQuote() {
    }

    public static void main(String[] args) {
        List<FreightQuote> saved = new ArrayList<>();
        QuoteFreightUseCase quoteFreight = assemble(saved::add, Clock.systemUTC());

        quoteFreight.quote(new QuoteFreightCommand(
                new WarehouseId("SEOUL-1"), new WarehouseId("BUSAN-1"), new Quantity(10)));

        saved.forEach(quote -> System.out.printf("%s -> %s, %d개, %d원%n",
                quote.from().value(), quote.to().value(), quote.quantity().value(), quote.totalWon()));
    }

    /** 모든 구현 클래스를 아는 유일한 곳이다. 스프링을 쓰면 컨테이너가 이 메서드의 일을 대신한다. */
    static QuoteFreightUseCase assemble(SaveFreightQuotePort saveFreightQuotePort, Clock clock) {
        return new QuoteFreightService(
                new FixedFreightRateAdapter(new FreightRate(150)), saveFreightQuotePort, clock);
    }
}
