package com.example.inventory.chapter09.freight.application.service;

import com.example.inventory.chapter09.common.UseCase;
import com.example.inventory.chapter09.freight.application.port.in.QuoteFreightCommand;
import com.example.inventory.chapter09.freight.application.port.in.QuoteFreightUseCase;
import com.example.inventory.chapter09.freight.application.port.out.LoadFreightRatePort;
import com.example.inventory.chapter09.freight.application.port.out.SaveFreightQuotePort;
import com.example.inventory.chapter09.freight.domain.FreightQuote;
import com.example.inventory.chapter09.freight.domain.FreightRate;
import java.time.Clock;
import java.util.UUID;

/**
 * {@code @Transactional}이 없는 것은 의도한 것이다. 붙이면 외부 API의 응답을 기다리는 동안 DB 커넥션을 붙잡는다.
 * 저장은 INSERT 한 번이라 트랜잭션으로 묶을 것도 없다.
 *
 * <p>public인 이유는 plain 패키지가 new로 조립하기 때문이다. 스캔만 쓴다면 package-private이 낫다.
 */
@UseCase
public class QuoteFreightService implements QuoteFreightUseCase {

    private final LoadFreightRatePort loadFreightRatePort;
    private final SaveFreightQuotePort saveFreightQuotePort;
    private final Clock clock;

    public QuoteFreightService(
            LoadFreightRatePort loadFreightRatePort, SaveFreightQuotePort saveFreightQuotePort, Clock clock) {
        this.loadFreightRatePort = loadFreightRatePort;
        this.saveFreightQuotePort = saveFreightQuotePort;
        this.clock = clock;
    }

    @Override
    public FreightQuote quote(QuoteFreightCommand command) {
        FreightRate rate = loadFreightRatePort.loadRate(command.from(), command.to());
        FreightQuote quote = new FreightQuote(
                UUID.randomUUID(), command.from(), command.to(), command.quantity(), rate, clock.instant());
        saveFreightQuotePort.save(quote);
        return quote;
    }
}
