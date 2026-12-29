package com.example.inventory.chapter01.layered.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import com.example.inventory.chapter01.layered.persistence.StockEntity;
import com.example.inventory.chapter01.layered.persistence.StockEntityRepository;
import com.example.inventory.chapter01.shared.InsufficientStockException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** 문제 재현 1. 규칙 하나를 확인하는 데도 리포지토리 대역이 필요하다. */
class StockServiceTest {

    private final StockEntityRepository repository = mock();
    private final StockService service = new StockService(repository);
    private final StockEntity seoul = new StockEntity("SEOUL-1", "SKU-1", 3);
    private final StockEntity busan = new StockEntity("BUSAN-1", "SKU-1", 0);

    @BeforeEach
    void setUp() {
        given(repository.findByWarehouseIdAndSku("SEOUL-1", "SKU-1")).willReturn(Optional.of(seoul));
        given(repository.findByWarehouseIdAndSku("BUSAN-1", "SKU-1")).willReturn(Optional.of(busan));
    }

    @Test
    void 이동은_보유_수량을_넘으면_거절한다() {
        assertThatThrownBy(() -> service.transfer("SEOUL-1", "BUSAN-1", "SKU-1", 5))
                .isInstanceOf(InsufficientStockException.class);

        assertThat(seoul.getOnHand()).isEqualTo(3);
    }

    @Test
    void 버그_재현_폐기는_검사를_빠뜨려_재고가_음수가_된다() {
        service.writeOff("SEOUL-1", "SKU-1", 5);

        assertThat(seoul.getOnHand()).isEqualTo(-2);
    }
}
