package com.example.inventory.chapter12.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** 헥사고날 쪽 방향은 10장의 전체 검사가 맡는다. 여기서는 계층형의 방향과 두 모듈의 독립을 검사한다. */
@AnalyzeClasses(packages = "com.example.inventory", importOptions = DoNotIncludeTests.class)
class ModuleStyleTest {

    private static final String NOTICE = "..chapter12.notice..";
    private static final String[] STOCK_TRANSFER = {"..chapter04..", "..chapter05..", "..chapter06.."};

    @ArchTest
    static final ArchRule 공지는_아래_계층으로만_의존한다 = layeredArchitecture()
            .consideringOnlyDependenciesInAnyPackage(NOTICE)
            .layer("web").definedBy("..chapter12.notice.web..")
            .layer("service").definedBy("..chapter12.notice.service..")
            .layer("persistence").definedBy("..chapter12.notice.persistence..")
            .whereLayer("web").mayNotBeAccessedByAnyLayer()
            .whereLayer("service").mayOnlyBeAccessedByLayers("web")
            .whereLayer("persistence").mayOnlyBeAccessedByLayers("service");

    @ArchTest
    static final ArchRule 공지는_재고_이동을_모른다 = noClasses()
            .that().resideInAPackage(NOTICE)
            .should().dependOnClassesThat().resideInAnyPackage(STOCK_TRANSFER);

    @ArchTest
    static final ArchRule 재고_이동은_공지를_모른다 = noClasses()
            .that().resideInAnyPackage(STOCK_TRANSFER)
            .should().dependOnClassesThat().resideInAPackage(NOTICE);
}
