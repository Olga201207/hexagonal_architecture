package com.example.inventory.chapter08.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** 전략마다 "누가 무엇을 모르는가"가 다르다. 그 차이를 규칙으로 고정한다. */
@AnalyzeClasses(packages = "com.example.inventory.chapter08", importOptions = DoNotIncludeTests.class)
class MappingBoundaryTest {

    @ArchTest
    static final ArchRule 전략끼리는_서로_의존하지_않는다 =
            slices().matching("com.example.inventory.chapter08.(nomapping|twoway|full|oneway)..")
                    .should().notDependOnEachOther();

    @ArchTest
    static final ArchRule 매핑하지_않기를_뺀_도메인은_JPA를_모른다 =
            noClasses().that().resideInAnyPackage("..twoway.domain..", "..full.domain..", "..oneway.domain..")
                    .should().dependOnClassesThat().resideInAPackage("jakarta.persistence..");

    @ArchTest
    static final ArchRule 완전_매핑의_웹은_8장의_도메인_모델을_모른다 =
            noClasses().that().resideInAPackage("..full.adapter.in.web..")
                    .should().dependOnClassesThat().resideInAPackage("..chapter08.full.domain..");

    @ArchTest
    static final ArchRule 매핑하지_않기의_웹은_엔티티를_모른다 =
            noClasses().that().resideInAPackage("..nomapping.adapter.in.web..")
                    .should().dependOnClassesThat().haveSimpleName("Warehouse");
}
