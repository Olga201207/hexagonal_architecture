package com.example.inventory.chapter04.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.inventory.chapter04.application.port.in.StockLevel;
import com.example.inventory.chapter04.domain.Quantity;
import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.StockNotFoundException;
import com.example.inventory.chapter04.domain.WarehouseId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GetStockLevelServiceTest {

    private static final StockId ID = new StockId(new WarehouseId("ICN-01"), new Sku("KEYBOARD-87"));

    private final InMemoryInventory inventory = new InMemoryInventory();
    private final GetStockLevelService service = new GetStockLevelService(inventory);

    @Test
    @DisplayName("보유 수량을 잠그지 않고 읽는다")
    void readsWithoutLock() {
        inventory.put(ID, 7);

        assertThat(service.getStockLevel(ID)).isEqualTo(new StockLevel(ID, new Quantity(7)));
        assertThat(inventory.lockOrder()).isEmpty();
    }

    @Test
    @DisplayName("취급하지 않는 재고는 0이 아니라 없음으로 알린다")
    void distinguishesMissingFromZero() {
        assertThatThrownBy(() -> service.getStockLevel(ID)).isInstanceOf(StockNotFoundException.class);
    }
}
