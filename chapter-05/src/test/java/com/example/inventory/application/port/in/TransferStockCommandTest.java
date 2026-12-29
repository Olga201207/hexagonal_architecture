package com.example.inventory.application.port.in;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.inventory.domain.IdempotencyKey;
import com.example.inventory.domain.Quantity;
import com.example.inventory.domain.Sku;
import com.example.inventory.domain.WarehouseId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("웹을 거치지 않아도 커맨드가 잘못된 값을 막는다")
class TransferStockCommandTest {

    private static final IdempotencyKey KEY = new IdempotencyKey("key-1");
    private static final Sku SKU = new Sku("SKU-1");
    private static final WarehouseId SEOUL = new WarehouseId("SEOUL-1");
    private static final WarehouseId BUSAN = new WarehouseId("BUSAN-1");

    @Test
    void 수량이_1이면_만들_수_있다() {
        assertThatCode(() -> new TransferStockCommand(KEY, SKU, SEOUL, BUSAN, new Quantity(1)))
                .doesNotThrowAnyException();
    }

    @Test
    void 수량이_0이면_만들_수_없다() {
        assertThatThrownBy(() -> new TransferStockCommand(KEY, SKU, SEOUL, BUSAN, new Quantity(0)))
                .isInstanceOf(InvalidCommandException.class);
    }

    @Test
    void 출발과_도착_창고가_같으면_만들_수_없다() {
        assertThatThrownBy(() -> new TransferStockCommand(KEY, SKU, SEOUL, SEOUL, new Quantity(1)))
                .isInstanceOf(InvalidCommandException.class);
    }

    @Test
    void 값이_빠지면_만들_수_없다() {
        assertThatThrownBy(() -> new TransferStockCommand(null, SKU, SEOUL, BUSAN, new Quantity(1)))
                .isInstanceOf(InvalidCommandException.class);
    }
}
