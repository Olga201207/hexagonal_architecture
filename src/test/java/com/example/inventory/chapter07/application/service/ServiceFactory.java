package com.example.inventory.chapter07.application.service;

import com.example.inventory.chapter07.application.port.in.ApplyStockCountUseCase;
import com.example.inventory.chapter07.application.port.out.LoadCountedStockPort;
import com.example.inventory.chapter07.application.port.out.SaveCountedStockPort;

/** 같은 테스트를 다른 구현으로도 돌릴 수 있게 서비스를 만드는 방법을 바꿔 끼운다. */
@FunctionalInterface
interface ServiceFactory {

    ApplyStockCountUseCase create(LoadCountedStockPort loadPort, SaveCountedStockPort savePort);
}
