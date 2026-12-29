package com.example.inventory.chapter11.supplier.application;

import com.example.inventory.chapter11.supplier.application.port.out.LoadSupplierPort;
import com.example.inventory.chapter11.supplier.application.port.out.SaveSupplierPort;
import com.example.inventory.chapter11.supplier.domain.DuplicateSupplierException;
import com.example.inventory.chapter11.supplier.domain.Supplier;
import com.example.inventory.chapter11.supplier.domain.SupplierCode;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

class InMemorySuppliers implements LoadSupplierPort, SaveSupplierPort {

    private final Map<SupplierCode, Supplier> suppliers = new HashMap<>();

    @Override
    public Optional<Supplier> load(SupplierCode code) {
        return Optional.ofNullable(suppliers.get(code));
    }

    @Override
    public void add(Supplier supplier) {
        if (suppliers.putIfAbsent(supplier.code(), supplier) != null) {
            throw new DuplicateSupplierException(supplier.code());
        }
    }

    @Override
    public void update(Supplier supplier) {
        suppliers.put(supplier.code(), supplier);
    }
}
