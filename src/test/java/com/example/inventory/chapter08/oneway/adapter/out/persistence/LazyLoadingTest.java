package com.example.inventory.chapter08.oneway.adapter.out.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.inventory.chapter04.domain.WarehouseId;
import com.example.inventory.chapter08.oneway.application.port.out.LoadWarehousePort;
import com.example.inventory.chapter08.oneway.domain.Warehouse;
import com.example.inventory.chapter08.oneway.domain.WarehouseState;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

/** 단방향 매핑은 엔티티를 그대로 내보내므로 지연 로딩 문제가 남는다. */
@Tag("integration")
@SpringBootTest
@ActiveProfiles("chapter08")
class LazyLoadingTest {

    private static final WarehouseId SEOUL = new WarehouseId("SEOUL-1");

    @Autowired
    private LoadWarehousePort loadWarehousePort;

    @Autowired
    private TransactionTemplate transactionTemplate;

    @Test
    void 트랜잭션이_끝난_뒤_구역을_읽으면_실패한다() {
        WarehouseState state = loadWarehousePort.findById(SEOUL).orElseThrow();

        assertThat(state.closed()).isFalse();
        assertThatThrownBy(state::zones).isInstanceOf(LazyInitializationException.class);
    }

    @Test
    void 트랜잭션_안에서_도메인_모델로_옮기면_밖에서도_읽을_수_있다() {
        WarehouseState state = transactionTemplate.execute(
                status -> Warehouse.from(loadWarehousePort.findById(SEOUL).orElseThrow()));

        assertThat(state.zones()).containsExactly("A", "B");
    }
}
