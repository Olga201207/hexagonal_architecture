package com.example.inventory.chapter07.application.port.in;

import com.example.inventory.chapter04.domain.Sku;
import java.util.List;

/** 고친 SKU와 다시 세야 하는 SKU. 둘 다 SKU 순서다. 수량이 같았던 SKU는 넣지 않는다. */
public record ApplyStockCountResult(List<Sku> adjusted, List<Sku> recountRequired) {

    public ApplyStockCountResult {
        adjusted = List.copyOf(adjusted);
        recountRequired = List.copyOf(recountRequired);
    }
}
