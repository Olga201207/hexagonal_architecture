package com.example.inventory.chapter09.freight.adapter.out.persistence;

import com.example.inventory.chapter09.common.PersistenceAdapter;
import com.example.inventory.chapter09.freight.application.port.out.SaveFreightQuotePort;
import com.example.inventory.chapter09.freight.domain.FreightQuote;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.springframework.jdbc.core.simple.JdbcClient;

/** 추가만 하는 표라서 JPA 대신 SQL 한 줄로 저장한다. */
@PersistenceAdapter
class FreightQuotePersistenceAdapter implements SaveFreightQuotePort {

    private final JdbcClient jdbcClient;

    FreightQuotePersistenceAdapter(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public void save(FreightQuote quote) {
        jdbcClient.sql("""
                        INSERT INTO freight_quote
                            (id, from_warehouse_id, to_warehouse_id, quantity, won_per_unit, total_won, quoted_at)
                        VALUES (:id, :from, :to, :quantity, :wonPerUnit, :totalWon, :quotedAt)
                        """)
                .param("id", quote.id().toString())
                .param("from", quote.from().value())
                .param("to", quote.to().value())
                .param("quantity", quote.quantity().value())
                .param("wonPerUnit", quote.rate().wonPerUnit())
                .param("totalWon", quote.totalWon())
                // 시간대가 없는 값으로 넘겨, 서버의 시간대와 상관없이 UTC로 저장한다.
                .param("quotedAt", LocalDateTime.ofInstant(quote.quotedAt(), ZoneOffset.UTC))
                .update();
    }
}
