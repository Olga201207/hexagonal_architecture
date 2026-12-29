package com.example.inventory.chapter01.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.EvaluationResult;
import org.junit.jupiter.api.Test;

/** 웹이 영속성을 바로 부르는 지름길을 찾는다. 같은 규칙을 두 구현에 적용해 차이를 보여 준다. */
class LayerSkippingTest {

    private static final ArchRule WEB_DOES_NOT_SKIP_SERVICE = noClasses()
            .that().resideInAPackage("..web..")
            .should().dependOnClassesThat().resideInAPackage("..persistence..");

    @Test
    void 개선판은_계층을_건너뛰지_않는다() {
        WEB_DOES_NOT_SKIP_SERVICE.check(classesIn("improved"));
    }

    @Test
    void 개선판의_의존은_아래_계층으로만_향한다() {
        JavaClasses improved = classesIn("improved");

        noClasses().that().resideInAPackage("..persistence..")
                .should().dependOnClassesThat().resideInAnyPackage("..service..", "..web..").check(improved);
        noClasses().that().resideInAPackage("..service..")
                .should().dependOnClassesThat().resideInAPackage("..web..").check(improved);
    }

    @Test
    void 계층형의_지름길은_같은_규칙에_걸린다() {
        EvaluationResult result = WEB_DOES_NOT_SKIP_SERVICE.evaluate(classesIn("layered"));

        assertThat(result.getFailureReport().getDetails())
                .isNotEmpty()
                .allMatch(detail -> detail.contains("StockController"));
    }

    private static JavaClasses classesIn(String version) {
        return new ClassFileImporter()
                .withImportOption(new DoNotIncludeTests())
                .importPackages("com.example.inventory.chapter01." + version);
    }
}
