package com.example.inventory.chapter11.supplier.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.inventory.chapter11.supplier.domain.BusinessNumber;
import com.example.inventory.chapter11.supplier.domain.Supplier;
import com.example.inventory.chapter11.supplier.domain.SupplierCode;
import com.example.inventory.chapter11.supplier.domain.SupplierProfile;
import com.example.violation.chapter11.sharedcommand.SaveSupplierCommand;
import com.example.violation.chapter11.sharedcommand.SharedCommandSupplierService;
import java.lang.reflect.RecordComponent;
import org.junit.jupiter.api.Test;

/** 등록과 수정이 Command를 함께 쓸 때 생기는 문제와, 나눈 뒤의 모습을 비교한다. */
class SharedCommandTest {

    private static final SupplierCode CODE = new SupplierCode("SUP-1");
    private static final BusinessNumber BUSINESS_NUMBER = new BusinessNumber("1234567890");
    private static final SupplierProfile PROFILE = new SupplierProfile("한빛상사", "order@hanbit.example");

    private final InMemorySuppliers suppliers = new InMemorySuppliers();
    private final SharedCommandSupplierService sharedService = new SharedCommandSupplierService(suppliers, suppliers);

    @Test
    void 함께_쓰면_등록에서_빠진_값을_Command가_막지_못한다() {
        assertThatCode(() -> new SaveSupplierCommand(CODE, null, PROFILE)).doesNotThrowAnyException();
    }

    @Test
    void 함께_쓰면_수정에_넣은_사업자등록번호가_조용히_무시된다() {
        sharedService.register(new SaveSupplierCommand(CODE, BUSINESS_NUMBER, PROFILE));

        sharedService.update(new SaveSupplierCommand(CODE, new BusinessNumber("9999999999"), PROFILE));

        assertThat(suppliers.load(CODE)).map(Supplier::businessNumber).contains(BUSINESS_NUMBER);
    }

    @Test
    void 나누면_등록은_빠진_값을_막고_수정은_그_값을_받지_않는다() {
        assertThatThrownBy(() -> new RegisterSupplierCommand(CODE, null, PROFILE))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("사업자등록번호");
        assertThat(UpdateSupplierCommand.class.getRecordComponents())
                .extracting(RecordComponent::getName)
                .containsExactly("code", "profile");
    }
}
