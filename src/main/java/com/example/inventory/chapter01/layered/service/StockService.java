package com.example.inventory.chapter01.layered.service;

import com.example.inventory.chapter01.layered.persistence.StockEntity;
import com.example.inventory.chapter01.layered.persistence.StockEntityRepository;
import com.example.inventory.chapter01.shared.InsufficientStockException;
import com.example.inventory.chapter01.shared.StockNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 재고를 바꾸는 기능이 모두 모인 서비스. 규칙도 메서드마다 기억해서 적어야 한다. */
@Service
public class StockService {

    private final StockEntityRepository stockRepository;

    public StockService(StockEntityRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    @Transactional
    public void transfer(String fromWarehouseId, String toWarehouseId, String sku, long quantity) {
        StockEntity source = find(fromWarehouseId, sku);
        StockEntity destination = find(toWarehouseId, sku);
        if (source.getOnHand() < quantity) {
            throw new InsufficientStockException(fromWarehouseId, sku, quantity, source.getOnHand());
        }
        source.setOnHand(source.getOnHand() - quantity);
        destination.setOnHand(destination.getOnHand() + quantity);
    }

    @Transactional
    public void receive(String warehouseId, String sku, long quantity) {
        StockEntity stock = find(warehouseId, sku);
        stock.setOnHand(stock.getOnHand() + quantity);
    }

    /** 파손된 상품을 폐기한다. 일부러 남긴 버그: transfer에 있는 수량 검사를 빠뜨려 재고가 음수가 된다. */
    @Transactional
    public void writeOff(String warehouseId, String sku, long quantity) {
        StockEntity stock = find(warehouseId, sku);
        stock.setOnHand(stock.getOnHand() - quantity);
    }

    private StockEntity find(String warehouseId, String sku) {
        return stockRepository.findByWarehouseIdAndSku(warehouseId, sku)
                .orElseThrow(() -> new StockNotFoundException(warehouseId, sku));
    }
}
