package com.example.inventory.chapter09.configuration;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.inventory.chapter04.application.port.in.TransferStockUseCase;
import com.example.inventory.chapter04.application.port.out.LoadStockPort;
import com.example.inventory.chapter04.application.port.out.SaveStockPort;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.Stock;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter09.freight.application.port.in.QuoteFreightUseCase;
import com.example.inventory.chapter09.freight.application.port.out.SaveFreightQuotePort;
import com.example.inventory.chapter09.freight.domain.FreightQuote;
import com.example.inventory.chapter09.freight.domain.FreightRate;
import com.example.inventory.chapter09.support.MySqlTestConfiguration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

/** 영속성 모듈 설정 하나만 불러온다. {@code @DataJpaTest}는 DB 자동 설정과 테스트마다의 롤백을 맡는다. */
@Tag("integration")
@DataJpaTest
@ContextConfiguration(classes = {PersistenceModuleConfiguration.class, MySqlTestConfiguration.class})
@ActiveProfiles({"chapter09", "local"})
class PersistenceModuleConfigurationTest {

    private static final StockId SEOUL_KEYBOARD = new StockId(new WarehouseId("SEOUL-1"), new Sku("KB-87"));

    @Autowired
    private ApplicationContext context;

    @Autowired
    private LoadStockPort loadStockPort;

    @Autowired
    private SaveStockPort saveStockPort;

    @Autowired
    private SaveFreightQuotePort saveFreightQuotePort;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void 웹과_유스케이스_없이_영속성만_뜬다() {
        assertThat(context.getBeansWithAnnotation(Controller.class)).isEmpty();
        assertThat(context.getBeansOfType(TransferStockUseCase.class)).isEmpty();
        assertThat(context.getBeansOfType(QuoteFreightUseCase.class)).isEmpty();
    }

    @Test
    void 영속성만으로_6장의_재고_어댑터가_동작한다() {
        saveStockPort.save(Stock.restore(SEOUL_KEYBOARD, new Quantity(42)));

        assertThat(loadStockPort.findById(SEOUL_KEYBOARD)).get()
                .extracting(Stock::onHand).isEqualTo(new Quantity(42));
    }

    @Test
    void 견적의_금액과_UTC_시각을_저장한다() {
        FreightQuote quote = new FreightQuote(UUID.randomUUID(), new WarehouseId("SEOUL-1"),
                new WarehouseId("BUSAN-1"), new Quantity(3), new FreightRate(200),
                Instant.parse("2026-01-02T03:04:05.123456Z"));

        saveFreightQuotePort.save(quote);

        String id = quote.id().toString();
        assertThat(jdbcTemplate.queryForObject(
                "SELECT total_won FROM freight_quote WHERE id = ?", Long.class, id)).isEqualTo(600);
        assertThat(jdbcTemplate.queryForObject(
                "SELECT quoted_at FROM freight_quote WHERE id = ?", LocalDateTime.class, id))
                .isEqualTo("2026-01-02T03:04:05.123456");
    }
}
