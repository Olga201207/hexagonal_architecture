package com.example.inventory.chapter02.domain;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.inventory.chapter04.domain.Quantity;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ReorderAdviceTest {

    @ParameterizedTest(name = "재고 {0}개, 예상 수요 {1}개면 안전 재고 {2}개, 발주 {3}개")
    @CsvSource({
            "30, 100, 20, 90",
            "120, 100, 20, 0",
            "119, 100, 20, 1",
            "500, 100, 20, 0",
            "0, 101, 21, 122", // 안전 재고 20.2개는 올림한다
            "0, 0, 0, 0",
    })
    void 예상_수요와_안전_재고에서_모자란_만큼_추천한다(long onHand, long expected, long safety, long order) {
        var advice = ReorderAdvice.of(new Quantity(onHand), new DemandForecast(new Quantity(expected)));

        assertThat(advice).isEqualTo(
                new ReorderAdvice(new Quantity(expected), new Quantity(safety), new Quantity(order)));
    }
}
