package com.example.inventory.chapter07.domain;

import static com.example.inventory.chapter07.support.CountedStockFixture.stock;
import static org.assertj.core.api.Assertions.assertThat;

import com.example.inventory.chapter04.domain.Quantity;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CountedStockTest {

    @ParameterizedTest(name = "장부 {0}, 실사 {1} -> {2}, 반영 후 {3}")
    @CsvSource({
            "100, 100, MATCHED,          100",
            // 10%까지는 고치고, 하나라도 넘으면 고치지 않는다.
            "100,  90, ADJUSTED,          90",
            "100,  89, RECOUNT_REQUIRED, 100",
            "100, 110, ADJUSTED,         110",
            "100, 111, RECOUNT_REQUIRED, 100",
            // 장부가 10개보다 적으면 하나만 달라도 10%를 넘는다.
            " 10,   9, ADJUSTED,           9",
            "  9,   8, RECOUNT_REQUIRED,   9",
            "  0,   0, MATCHED,            0",
            "  0,   1, RECOUNT_REQUIRED,   0",
            // long의 최댓값에서도 계산이 넘치지 않는다.
            "9223372036854775807, 0, RECOUNT_REQUIRED, 9223372036854775807",
            "0, 9223372036854775807, RECOUNT_REQUIRED, 0",
    })
    void 차이가_장부의_10퍼센트_이내일_때만_고친다(long onHand, long counted, CountOutcome outcome, long after) {
        CountedStock stock = stock().onHand(onHand).build();

        assertThat(stock.apply(new Quantity(counted))).isEqualTo(outcome);
        assertThat(stock.onHand()).isEqualTo(new Quantity(after));
    }
}
