package com.example.inventory.chapter04.application.port.in;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.example.inventory.chapter04.domain.IdempotencyKey;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.WarehouseId;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TransferStockCommandTest {

    private static final IdempotencyKey KEY = new IdempotencyKey("req-1");
    private static final Sku SKU = new Sku("KEYBOARD-87");
    private static final WarehouseId ICN = new WarehouseId("ICN-01");
    private static final WarehouseId PUS = new WarehouseId("PUS-01");
    private static final Quantity ONE = new Quantity(1);

    @Test
    @DisplayName("수량 1부터 만들 수 있다")
    void acceptsSmallestQuantity() {
        assertThatCode(() -> new TransferStockCommand(KEY, SKU, ICN, PUS, ONE)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("수량 0은 거절한다")
    void rejectsZeroQuantity() {
        assertInvalid(() -> new TransferStockCommand(KEY, SKU, ICN, PUS, Quantity.ZERO));
    }

    @Test
    @DisplayName("같은 창고로는 옮길 수 없다")
    void rejectsSameWarehouse() {
        assertInvalid(() -> new TransferStockCommand(KEY, SKU, ICN, new WarehouseId("ICN-01"), ONE));
    }

    @Test
    @DisplayName("빠진 값이 있으면 거절한다")
    void rejectsMissingValues() {
        assertInvalid(() -> new TransferStockCommand(null, SKU, ICN, PUS, ONE));
        assertInvalid(() -> new TransferStockCommand(KEY, null, ICN, PUS, ONE));
        assertInvalid(() -> new TransferStockCommand(KEY, SKU, null, PUS, ONE));
        assertInvalid(() -> new TransferStockCommand(KEY, SKU, ICN, null, ONE));
        assertInvalid(() -> new TransferStockCommand(KEY, SKU, ICN, PUS, null));
    }

    private static void assertInvalid(ThrowingCallable creation) {
        assertThatExceptionOfType(InvalidCommandException.class).isThrownBy(creation);
    }
}
