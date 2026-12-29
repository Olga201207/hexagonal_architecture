package com.example.inventory.chapter11.supplier.application.port.out;

import com.example.inventory.chapter11.supplier.domain.Supplier;

/** 아웃고잉 포트는 생략하지 않는다. 없으면 서비스가 JPA 어댑터에 의존하게 된다. */
public interface SaveSupplierPort {

    /** 같은 코드가 이미 있으면 DuplicateSupplierException을 던진다. */
    void add(Supplier supplier);

    void update(Supplier supplier);
}
