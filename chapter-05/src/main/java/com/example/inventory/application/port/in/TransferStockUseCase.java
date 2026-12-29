package com.example.inventory.application.port.in;

public interface TransferStockUseCase {

    /**
     * 같은 멱등키와 같은 내용으로 다시 호출하면 처음 결과를 그대로 반환한다.
     *
     * @throws com.example.inventory.domain.StockNotFoundException 창고에 해당 재고가 없을 때
     * @throws com.example.inventory.domain.InsufficientStockException 출발 창고의 재고가 부족할 때
     * @throws com.example.inventory.domain.IdempotencyKeyConflictException 같은 키를 다른 내용에 썼을 때
     */
    TransferStockResult transfer(TransferStockCommand command);
}
