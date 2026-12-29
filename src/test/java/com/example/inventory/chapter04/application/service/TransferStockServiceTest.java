package com.example.inventory.chapter04.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.inventory.chapter04.application.port.in.TransferStockCommand;
import com.example.inventory.chapter04.application.port.in.TransferStockResult;
import com.example.inventory.chapter04.application.port.in.TransferStockUseCase;
import com.example.inventory.chapter04.domain.IdempotencyKey;
import com.example.inventory.chapter04.domain.IdempotencyKeyConflictException;
import com.example.inventory.chapter04.domain.InsufficientStockException;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.StockNotFoundException;
import com.example.inventory.chapter04.domain.StockTransfer;
import com.example.inventory.chapter04.domain.WarehouseId;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TransferStockServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-15T09:00:00Z");
    private static final Sku KEYBOARD = new Sku("KEYBOARD-87");
    private static final WarehouseId ICN = new WarehouseId("ICN-01");
    private static final WarehouseId PUS = new WarehouseId("PUS-01");
    private static final StockId ICN_KEYBOARD = new StockId(ICN, KEYBOARD);
    private static final StockId PUS_KEYBOARD = new StockId(PUS, KEYBOARD);

    private final InMemoryInventory inventory = new InMemoryInventory();
    private final TransferStockUseCase useCase = new TransferStockService(
            inventory, inventory, inventory, inventory, Clock.fixed(NOW, ZoneOffset.UTC));

    @BeforeEach
    void setUp() {
        inventory.put(ICN_KEYBOARD, 10);
        inventory.put(PUS_KEYBOARD, 2);
    }

    @Test
    @DisplayName("출고 창고에서 빠진 만큼 입고 창고에 늘어나고 기록이 남는다")
    void movesStock() {
        TransferStockResult result = useCase.transfer(command("req-1", ICN, PUS, 4));

        assertStock(6, 6);
        assertThat(result.transferredAt()).isEqualTo(NOW);
        assertThat(inventory.transfers()).containsExactly(new StockTransfer(
                result.transferId(), new IdempotencyKey("req-1"), KEYBOARD, ICN, PUS, new Quantity(4), NOW));
    }

    @Test
    @DisplayName("재고가 부족하면 아무것도 저장하지 않는다")
    void savesNothingWhenInsufficient() {
        assertThatThrownBy(() -> useCase.transfer(command("req-1", ICN, PUS, 11)))
                .isInstanceOf(InsufficientStockException.class);

        assertStock(10, 2);
        assertThat(inventory.transfers()).isEmpty();
    }

    @Test
    @DisplayName("입고 창고가 취급하지 않는 SKU면 거절한다")
    void rejectsUnknownDestination() {
        WarehouseId unknown = new WarehouseId("CJU-01");

        assertThatThrownBy(() -> useCase.transfer(command("req-1", ICN, unknown, 1)))
                .isInstanceOfSatisfying(StockNotFoundException.class,
                        e -> assertThat(e.stockId()).isEqualTo(new StockId(unknown, KEYBOARD)));

        assertStock(10, 2);
    }

    @Test
    @DisplayName("같은 멱등키로 다시 요청하면 한 번만 옮기고 처음 결과를 돌려준다")
    void replaysSameRequest() {
        TransferStockResult first = useCase.transfer(command("req-1", ICN, PUS, 10));

        TransferStockResult second = useCase.transfer(command("req-1", ICN, PUS, 10));

        assertThat(second).isEqualTo(first);
        assertStock(0, 12);
        assertThat(inventory.transfers()).hasSize(1);
    }

    @Test
    @DisplayName("같은 멱등키를 다른 내용에 쓰면 거절한다")
    void rejectsReusedKeyWithDifferentContent() {
        useCase.transfer(command("req-1", ICN, PUS, 4));

        assertThatThrownBy(() -> useCase.transfer(command("req-1", ICN, PUS, 5)))
                .isInstanceOf(IdempotencyKeyConflictException.class);
        assertThatThrownBy(() -> useCase.transfer(command("req-1", PUS, ICN, 4)))
                .isInstanceOf(IdempotencyKeyConflictException.class);

        assertStock(6, 6);
    }

    @Test
    @DisplayName("실패한 요청은 키를 소모하지 않아, 재고가 채워지면 같은 키로 다시 할 수 있다")
    void failedRequestDoesNotConsumeKey() {
        assertThatThrownBy(() -> useCase.transfer(command("req-1", ICN, PUS, 11)))
                .isInstanceOf(InsufficientStockException.class);
        inventory.put(ICN_KEYBOARD, 11);

        useCase.transfer(command("req-1", ICN, PUS, 11));

        assertStock(0, 13);
    }

    @Test
    @DisplayName("이동 방향이 반대여도 같은 순서로 잠근다")
    void locksInSameOrderRegardlessOfDirection() {
        useCase.transfer(command("req-1", ICN, PUS, 1));
        useCase.transfer(command("req-2", PUS, ICN, 1));

        assertThat(inventory.lockOrder())
                .containsExactly(ICN_KEYBOARD, PUS_KEYBOARD, ICN_KEYBOARD, PUS_KEYBOARD);
    }

    private void assertStock(long icn, long pus) {
        assertThat(inventory.onHand(ICN_KEYBOARD)).isEqualTo(icn);
        assertThat(inventory.onHand(PUS_KEYBOARD)).isEqualTo(pus);
    }

    private static TransferStockCommand command(String key, WarehouseId from, WarehouseId to, long quantity) {
        return new TransferStockCommand(
                new IdempotencyKey(key), KEYBOARD, from, to, new Quantity(quantity));
    }
}
