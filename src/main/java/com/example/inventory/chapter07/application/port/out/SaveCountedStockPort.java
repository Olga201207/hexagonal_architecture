package com.example.inventory.chapter07.application.port.out;

import com.example.inventory.chapter07.domain.CountedStock;
import java.util.List;

public interface SaveCountedStockPort {

    void save(CountedStock stock);

    void saveAll(List<CountedStock> stocks);
}
