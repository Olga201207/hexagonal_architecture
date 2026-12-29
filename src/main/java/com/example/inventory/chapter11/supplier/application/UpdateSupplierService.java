package com.example.inventory.chapter11.supplier.application;

import com.example.inventory.chapter11.supplier.application.port.out.LoadSupplierPort;
import com.example.inventory.chapter11.supplier.application.port.out.SaveSupplierPort;
import com.example.inventory.chapter11.supplier.domain.Supplier;
import com.example.inventory.chapter11.supplier.domain.SupplierNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 의도한 지름길: 인커밍 포트 없이 컨트롤러가 바로 부른다. 이유와 그만둘 조건은 docs/adr/0001에 있다. */
@Service
public class UpdateSupplierService {

    private final LoadSupplierPort loadSupplierPort;
    private final SaveSupplierPort saveSupplierPort;

    public UpdateSupplierService(LoadSupplierPort loadSupplierPort, SaveSupplierPort saveSupplierPort) {
        this.loadSupplierPort = loadSupplierPort;
        this.saveSupplierPort = saveSupplierPort;
    }

    @Transactional
    public void update(UpdateSupplierCommand command) {
        Supplier supplier = loadSupplierPort.load(command.code())
                .orElseThrow(() -> new SupplierNotFoundException(command.code()));
        saveSupplierPort.update(supplier.withProfile(command.profile()));
    }
}
