package com.example.inventory.chapter04.application.port.in;

import com.example.inventory.chapter04.domain.IdempotencyKeyConflictException;
import com.example.inventory.chapter04.domain.InsufficientStockException;
import com.example.inventory.chapter04.domain.StockNotFoundException;

public interface TransferStockUseCase {

    /**
     * 한 창고의 재고를 다른 창고로 옮긴다. 같은 멱등키와 같은 내용으로 다시 부르면
     * 재고를 또 옮기지 않고 처음 결과를 반환한다.
     *
     * @throws StockNotFoundException 어느 한쪽 창고가 그 SKU를 취급하지 않을 때
     * @throws InsufficientStockException 출고 창고의 보유 수량이 모자랄 때
     * @throws IdempotencyKeyConflictException 같은 멱등키가 다른 내용의 요청에 이미 쓰였을 때
     */
    TransferStockResult transfer(TransferStockCommand command);
}
