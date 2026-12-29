package com.example.violation.chapter11.sharedcommand;

import com.example.inventory.chapter11.supplier.application.port.out.LoadSupplierPort;
import com.example.inventory.chapter11.supplier.application.port.out.SaveSupplierPort;
import com.example.inventory.chapter11.supplier.domain.Supplier;

/** 일부러 잘못 만든 코드: 등록과 수정이 같은 Command를 받는다. */
public class SharedCommandSupplierService {

    private final LoadSupplierPort loadSupplierPort;
    private final SaveSupplierPort saveSupplierPort;

    public SharedCommandSupplierService(LoadSupplierPort loadSupplierPort, SaveSupplierPort saveSupplierPort) {
        this.loadSupplierPort = loadSupplierPort;
        this.saveSupplierPort = saveSupplierPort;
    }

    public void register(SaveSupplierCommand command) {
        saveSupplierPort.add(new Supplier(command.code(), command.businessNumber(), command.profile()));
    }

    public void update(SaveSupplierCommand command) {
        Supplier supplier = loadSupplierPort.load(command.code()).orElseThrow();
        saveSupplierPort.update(supplier.withProfile(command.profile()));
    }
}
