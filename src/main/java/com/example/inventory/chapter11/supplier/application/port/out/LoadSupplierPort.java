package com.example.inventory.chapter11.supplier.application.port.out;

import com.example.inventory.chapter11.supplier.domain.Supplier;
import com.example.inventory.chapter11.supplier.domain.SupplierCode;
import java.util.Optional;

public interface LoadSupplierPort {

    Optional<Supplier> load(SupplierCode code);
}
