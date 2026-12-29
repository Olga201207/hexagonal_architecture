package com.example.inventory.chapter02.application.port.in;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.inventory.chapter04.application.port.in.InvalidCommandException;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.WarehouseId;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AdviseReorderCommandTest {

    @ParameterizedTest
    @ValueSource(ints = {1, 90})
    void 예측_기간은_1일부터_90일까지다(int days) {
        assertThatCode(() -> commandFor(days)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 91})
    void 범위를_벗어난_기간은_거부한다(int days) {
        assertThatThrownBy(() -> commandFor(days)).isInstanceOf(InvalidCommandException.class);
    }

    private static AdviseReorderCommand commandFor(int days) {
        return new AdviseReorderCommand(new WarehouseId("SEOUL-1"), new Sku("KB-87"), Quantity.ZERO, days);
    }
}
