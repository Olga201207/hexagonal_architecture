package com.example.inventory.chapter11.supplier.application;

import com.example.inventory.chapter11.supplier.application.port.out.SaveSupplierPort;
import com.example.inventory.chapter11.supplier.domain.Supplier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 의도한 지름길: 인커밍 포트 없이 컨트롤러가 바로 부른다. 이유와 그만둘 조건은 docs/adr/0001에 있다. */
@Service
public class RegisterSupplierService {

    private final SaveSupplierPort saveSupplierPort;

    public RegisterSupplierService(SaveSupplierPort saveSupplierPort) {
        this.saveSupplierPort = saveSupplierPort;
    }

    @Transactional
    public void register(RegisterSupplierCommand command) {
        saveSupplierPort.add(new Supplier(command.code(), command.businessNumber(), command.profile()));
    }
}
