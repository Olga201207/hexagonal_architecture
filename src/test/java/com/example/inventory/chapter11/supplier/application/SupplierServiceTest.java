package com.example.inventory.chapter11.supplier.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.inventory.chapter11.supplier.domain.BusinessNumber;
import com.example.inventory.chapter11.supplier.domain.DuplicateSupplierException;
import com.example.inventory.chapter11.supplier.domain.Supplier;
import com.example.inventory.chapter11.supplier.domain.SupplierCode;
import com.example.inventory.chapter11.supplier.domain.SupplierNotFoundException;
import com.example.inventory.chapter11.supplier.domain.SupplierProfile;
import org.junit.jupiter.api.Test;

/** 인커밍 포트가 없어도 서비스는 스프링 없이 테스트할 수 있다. */
class SupplierServiceTest {

    private static final SupplierCode CODE = new SupplierCode("SUP-1");
    private static final BusinessNumber BUSINESS_NUMBER = new BusinessNumber("1234567890");
    private static final SupplierProfile PROFILE = new SupplierProfile("한빛상사", "order@hanbit.example");

    private final InMemorySuppliers suppliers = new InMemorySuppliers();
    private final RegisterSupplierService registerService = new RegisterSupplierService(suppliers);
    private final UpdateSupplierService updateService = new UpdateSupplierService(suppliers, suppliers);

    @Test
    void 공급사를_등록한다() {
        registerService.register(new RegisterSupplierCommand(CODE, BUSINESS_NUMBER, PROFILE));

        assertThat(suppliers.load(CODE)).contains(new Supplier(CODE, BUSINESS_NUMBER, PROFILE));
    }

    @Test
    void 같은_코드로_두_번_등록할_수_없다() {
        var command = new RegisterSupplierCommand(CODE, BUSINESS_NUMBER, PROFILE);
        registerService.register(command);

        assertThatThrownBy(() -> registerService.register(command)).isInstanceOf(DuplicateSupplierException.class);
    }

    @Test
    void 수정해도_사업자등록번호는_그대로다() {
        registerService.register(new RegisterSupplierCommand(CODE, BUSINESS_NUMBER, PROFILE));
        var newProfile = new SupplierProfile("한빛유통", "new@hanbit.example");

        updateService.update(new UpdateSupplierCommand(CODE, newProfile));

        assertThat(suppliers.load(CODE)).contains(new Supplier(CODE, BUSINESS_NUMBER, newProfile));
    }

    @Test
    void 없는_공급사는_수정할_수_없다() {
        assertThatThrownBy(() -> updateService.update(new UpdateSupplierCommand(CODE, PROFILE)))
                .isInstanceOf(SupplierNotFoundException.class);
    }
}
