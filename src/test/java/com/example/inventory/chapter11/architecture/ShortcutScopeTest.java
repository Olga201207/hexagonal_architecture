package com.example.inventory.chapter11.architecture;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.violation.chapter11.sharedcommand.SharedCommandSupplierService;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Test;

/** 지름길이 기록한 곳 밖으로 번지지 않는지, 그만둘 조건이 되었는지 검사한다. */
class ShortcutScopeTest {

    private static final String NOWHERE = "nowhere";

    private static final JavaClasses CHAPTER_11 = classesIn("com.example.inventory.chapter11");

    @Test
    void 인커밍_포트는_공급사에서만_생략한다() {
        ShortcutRules.incomingPortIsSkippedOnlyIn("..chapter11.supplier..").check(CHAPTER_11);
    }

    @Test
    void 서비스는_조정_사유의_noservice에서만_생략한다() {
        ShortcutRules.serviceIsSkippedOnlyIn("..chapter11.adjustmentreason.noservice..").check(CHAPTER_11);
    }

    @Test
    void 공급사_서비스의_진입점은_하나씩이다() {
        ShortcutRules.SERVICE_HAS_ONE_ENTRY_POINT.check(classesIn("com.example.inventory.chapter11.supplier"));
    }

    @Test
    void 허용하지_않으면_지름길을_찾아낸다() {
        assertViolatedBy(ShortcutRules.incomingPortIsSkippedOnlyIn(NOWHERE), CHAPTER_11, "RegisterSupplierController");
        assertViolatedBy(ShortcutRules.serviceIsSkippedOnlyIn(NOWHERE), CHAPTER_11, "AdjustmentReasonPersistenceAdapter");
        assertViolatedBy(
                ShortcutRules.SERVICE_HAS_ONE_ENTRY_POINT,
                new ClassFileImporter().importClasses(SharedCommandSupplierService.class),
                "SharedCommandSupplierService");
    }

    private static void assertViolatedBy(ArchRule rule, JavaClasses classes, String violatingClass) {
        assertThat(rule.evaluate(classes).getFailureReport().getDetails())
                .anyMatch(detail -> detail.contains(violatingClass));
    }

    private static JavaClasses classesIn(String packageName) {
        return new ClassFileImporter().withImportOption(new DoNotIncludeTests()).importPackages(packageName);
    }
}
