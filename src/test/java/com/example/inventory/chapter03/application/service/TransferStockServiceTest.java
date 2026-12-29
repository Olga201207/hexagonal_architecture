package com.example.inventory.chapter03.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.inventory.chapter03.application.port.in.StockNotFoundException;
import com.example.inventory.chapter03.application.port.in.TransferStockCommand;
import com.example.inventory.chapter03.application.port.out.LoadStockPort;
import com.example.inventory.chapter03.application.port.out.SaveStockPort;
import com.example.inventory.chapter03.domain.Quantity;
import com.example.inventory.chapter03.domain.Sku;
import com.example.inventory.chapter03.domain.Stock;
import com.example.inventory.chapter03.domain.WarehouseId;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** 스프링과 DB 없이 포트를 메모리 구현으로 바꿔 검사한다. */
class TransferStockServiceTest {

    private static final Sku SKU = new Sku("KEYBOARD-01");
    private static final WarehouseId SEOUL = new WarehouseId(1);
    private static final WarehouseId BUSAN = new WarehouseId(2);

    private final InMemoryStocks stocks = new InMemoryStocks();
    private final TransferStockService service = new TransferStockService(stocks, stocks);

    @Test
    void 도착_창고에_재고가_없으면_새로_만든다() {
        stocks.save(new Stock(SEOUL, SKU, new Quantity(10)));

        service.transfer(new TransferStockCommand(SKU, SEOUL, BUSAN, new Quantity(4)));

        assertThat(stocks.saved.get(SEOUL)).isEqualTo(new Quantity(6));
        assertThat(stocks.saved.get(BUSAN)).isEqualTo(new Quantity(4));
    }

    @Test
    void 출발_창고에_재고가_없으면_실패한다() {
        assertThatThrownBy(() -> service.transfer(new TransferStockCommand(SKU, SEOUL, BUSAN, new Quantity(1))))
                .isInstanceOf(StockNotFoundException.class);

        assertThat(stocks.saved).isEmpty();
    }

    /** 수량만 복사해 두므로 save를 부르지 않으면 변경이 남지 않는다. */
    private static class InMemoryStocks implements LoadStockPort, SaveStockPort {

        private final Map<WarehouseId, Quantity> saved = new HashMap<>();

        @Override
        public Optional<Stock> load(WarehouseId warehouseId, Sku sku) {
            return Optional.ofNullable(saved.get(warehouseId)).map(onHand -> new Stock(warehouseId, sku, onHand));
        }

        @Override
        public void save(Stock stock) {
            saved.put(stock.warehouseId(), stock.onHand());
        }
    }
}
