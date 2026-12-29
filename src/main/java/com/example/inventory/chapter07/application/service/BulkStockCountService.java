package com.example.inventory.chapter07.application.service;

import static java.util.stream.Collectors.groupingBy;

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
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

/** 고친 후. 한꺼번에 읽고 저장한다. 결과는 {@link OneByOneStockCountService}와 같고 포트를 부르는 방법만 다르다. */
class BulkStockCountService implements ApplyStockCountUseCase {

    private final LoadCountedStockPort loadPort;
    private final SaveCountedStockPort savePort;

    BulkStockCountService(LoadCountedStockPort loadPort, SaveCountedStockPort savePort) {
        this.loadPort = loadPort;
        this.savePort = savePort;
    }

    @Override
    @Transactional
    public ApplyStockCountResult apply(ApplyStockCountCommand command) {
        List<StockId> ids = command.counted().keySet().stream()
                .sorted()
                .map(sku -> new StockId(command.warehouseId(), sku))
                .toList();
        List<CountedStock> stocks = loadPort.findAllByIdForUpdate(ids);
        ensureAllFound(ids, stocks);

        Map<CountOutcome, List<CountedStock>> byOutcome = stocks.stream()
                .collect(groupingBy(stock -> stock.apply(command.counted().get(stock.id().sku()))));
        List<CountedStock> adjusted = byOutcome.getOrDefault(CountOutcome.ADJUSTED, List.of());
        savePort.saveAll(adjusted);
        return new ApplyStockCountResult(
                skus(adjusted), skus(byOutcome.getOrDefault(CountOutcome.RECOUNT_REQUIRED, List.of())));
    }

    private static void ensureAllFound(List<StockId> ids, List<CountedStock> stocks) {
        Set<StockId> found = stocks.stream().map(CountedStock::id).collect(Collectors.toSet());
        ids.stream().filter(id -> !found.contains(id)).findFirst().ifPresent(id -> {
            throw new StockNotFoundException(id);
        });
    }

    private static List<Sku> skus(List<CountedStock> stocks) {
        return stocks.stream().map(stock -> stock.id().sku()).sorted().toList();
    }
}
