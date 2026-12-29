package com.example.inventory.chapter01.layered.web;

import com.example.inventory.chapter01.layered.persistence.StockEntity;
import com.example.inventory.chapter01.layered.persistence.StockEntityRepository;
import com.example.inventory.chapter01.layered.service.StockService;
import com.example.inventory.chapter01.shared.ReceiveStockRequest;
import com.example.inventory.chapter01.shared.StockLevel;
import com.example.inventory.chapter01.shared.StockNotFoundException;
import com.example.inventory.chapter01.shared.TransferStockRequest;
import com.example.inventory.chapter01.shared.WriteOffStockRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 서비스와 리포지토리를 함께 쓴다. 조회 하나 때문에 모든 웹 테스트가 영속성을 알아야 한다. */
@RestController
@RequestMapping("/layered")
class StockController {

    private final StockService stockService;
    private final StockEntityRepository stockRepository;

    StockController(StockService stockService, StockEntityRepository stockRepository) {
        this.stockService = stockService;
        this.stockRepository = stockRepository;
    }

    @PostMapping("/stock-transfers")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void transfer(@Valid @RequestBody TransferStockRequest request) {
        stockService.transfer(
                request.fromWarehouseId(), request.toWarehouseId(), request.sku(), request.quantity());
    }

    @PostMapping("/stock-receipts")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void receive(@Valid @RequestBody ReceiveStockRequest request) {
        stockService.receive(request.warehouseId(), request.sku(), request.quantity());
    }

    @PostMapping("/stock-write-offs")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void writeOff(@Valid @RequestBody WriteOffStockRequest request) {
        stockService.writeOff(request.warehouseId(), request.sku(), request.quantity());
    }

    /** 지름길: 서비스를 건너뛰어 품절 판단까지 컨트롤러로 올라왔다. */
    @GetMapping("/stocks/{warehouseId}/{sku}")
    StockLevel get(@PathVariable String warehouseId, @PathVariable String sku) {
        StockEntity stock = stockRepository.findByWarehouseIdAndSku(warehouseId, sku)
                .orElseThrow(() -> new StockNotFoundException(warehouseId, sku));
        return new StockLevel(warehouseId, sku, stock.getOnHand(), stock.getOnHand() == 0);
    }
}
