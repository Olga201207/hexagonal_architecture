package com.example.inventory.chapter02.application.port.out;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.inventory.chapter02.application.port.in.DemandForecastUnavailableException;
import com.example.inventory.chapter02.domain.DemandForecast;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.WarehouseId;
import org.junit.jupiter.api.Test;

/**
 * 포트의 구현이라면 모두 지켜야 하는 약속. 진짜와 가짜가 이 테스트를 함께 물려받는다.
 * 가짜가 진짜와 다르게 동작하면, 가짜로 통과한 서비스 테스트를 믿을 수 없기 때문이다.
 */
public abstract class LoadDemandForecastPortContract {

    protected static final WarehouseId SEOUL = new WarehouseId("SEOUL-1");
    protected static final Sku KEYBOARD = new Sku("KB-87");

    /** 매일 같은 수량이 나간다고 예측하는 구현을 준비한다. */
    protected abstract LoadDemandForecastPort sellingDaily(long dailyDemand, int days);

    /** 이 품목을 모르는 구현을 준비한다. */
    protected abstract LoadDemandForecastPort knowingNothing();

    @Test
    void 기간_전체의_수요를_합쳐서_돌려준다() {
        DemandForecast forecast = sellingDaily(12, 7).loadForecast(SEOUL, KEYBOARD, 7);

        assertThat(forecast).isEqualTo(new DemandForecast(new Quantity(84)));
    }

    @Test
    void 팔리지_않는_품목은_예외가_아니라_0이다() {
        DemandForecast forecast = sellingDaily(0, 7).loadForecast(SEOUL, KEYBOARD, 7);

        assertThat(forecast).isEqualTo(new DemandForecast(Quantity.ZERO));
    }

    @Test
    void 모르는_품목은_0이_아니라_예외다() {
        LoadDemandForecastPort port = knowingNothing();

        assertThatThrownBy(() -> port.loadForecast(SEOUL, KEYBOARD, 7))
                .isInstanceOf(DemandForecastUnavailableException.class);
    }
}
