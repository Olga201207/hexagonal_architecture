package com.example.inventory.chapter07.application.service;

import com.example.inventory.chapter04.domain.Sku;
import com.example.inventory.chapter04.domain.StockId;
import com.example.inventory.chapter04.domain.StockNotFoundException;
import com.example.inventory.chapter07.application.port.in.ApplyStockCountCommand;
import com.example.inventory.chapter07.application.port.in.ApplyStockCountResult;
import com.example.inventory.chapter07.application.port.in.ApplyStockCountUseCase;
import com.example.inventory.chapter07.application.port.out.LoadCountedStockPort;
import com.example.inventory.chapter07.application.port.out.SaveCountedStockPort;
import com.example.inventory.chapter07.domain.CountOutcome;
import com.example.inventory.chapter07.domain.CountedStock;
import java.util.ArrayList;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

/** 고치기 전. SKU마다 한 번씩 읽고 저장하므로 SKU가 1,000개면 조회도 1,000번이다. */
class OneByOneStockCountService implements ApplyStockCountUseCase {

    private final LoadCountedStockPort loadPort;
    private final SaveCountedStockPort savePort;

    OneByOneStockCountService(LoadCountedStockPort loadPort, SaveCountedStockPort savePort) {
        this.loadPort = loadPort;
        this.savePort = savePort;
    }

    @Override
    @Transactional
    public ApplyStockCountResult apply(ApplyStockCountCommand command) {
        // 저장하기 전에 모두 읽어, 없는 SKU가 있으면 아무것도 고치지 않는다. 정렬은 교착을 막는 잠금 순서다.
        List<CountedStock> stocks = command.counted().keySet().stream()
                .sorted()
                .map(sku -> load(new StockId(command.warehouseId(), sku)))
                .toList();

        List<Sku> adjusted = new ArrayList<>();
        List<Sku> recountRequired = new ArrayList<>();
        for (CountedStock stock : stocks) {
            Sku sku = stock.id().sku();
            CountOutcome outcome = stock.apply(command.counted().get(sku));
            if (outcome == CountOutcome.ADJUSTED) {
                savePort.save(stock);
                adjusted.add(sku);
            } else if (outcome == CountOutcome.RECOUNT_REQUIRED) {
                recountRequired.add(sku);
            }
        }
        return new ApplyStockCountResult(adjusted, recountRequired);
    }

    private CountedStock load(StockId id) {
        return loadPort.findByIdForUpdate(id).orElseThrow(() -> new StockNotFoundException(id));
    }
}
