package com.example.inventory.chapter04.domain;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class ValueObjectTest {

    @Test
    @DisplayName("수량은 0부터 허용하고 음수는 막는다")
    void quantityBoundary() {
        assertThatCode(() -> new Quantity(0)).doesNotThrowAnyException();
        assertThatIllegalArgumentException().isThrownBy(() -> new Quantity(-1));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", " ", "icn-01", "ICN 01", "ABCDEFGHIJABCDEFGHIJABCDEFGHIJABC"})
    @DisplayName("창고 코드와 SKU는 형식에 맞지 않으면 만들 수 없다")
    void rejectsMalformedCodes(String value) {
        assertThatIllegalArgumentException().isThrownBy(() -> new WarehouseId(value));
        assertThatIllegalArgumentException().isThrownBy(() -> new Sku(value));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"", "has space", "한글"})
    @DisplayName("멱등키는 공백 없는 ASCII만 허용한다")
    void rejectsMalformedIdempotencyKey(String value) {
        assertThatIllegalArgumentException().isThrownBy(() -> new IdempotencyKey(value));
    }

    @Test
    @DisplayName("멱등키는 64자까지 허용한다")
    void idempotencyKeyLengthBoundary() {
        assertThatCode(() -> new IdempotencyKey("k".repeat(64))).doesNotThrowAnyException();
        assertThatIllegalArgumentException().isThrownBy(() -> new IdempotencyKey("k".repeat(65)));
    }
}
