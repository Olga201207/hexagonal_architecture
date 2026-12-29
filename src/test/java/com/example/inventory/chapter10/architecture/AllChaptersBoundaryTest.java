package com.example.inventory.chapter10.architecture;

import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** 모든 장을 함께 검사한다. 앞으로 추가하는 장도 따로 등록하지 않아도 검사 대상이 된다. */
@AnalyzeClasses(packages = "com.example.inventory", importOptions = DoNotIncludeTests.class)
class AllChaptersBoundaryTest {

    @ArchTest
    static final ArchRule domain은_application과_adapter를_모른다 = BoundaryRules.DOMAIN_DOES_NOT_KNOW_OUTER_LAYERS;

    @ArchTest
    static final ArchRule application은_adapter를_모른다 = BoundaryRules.APPLICATION_DOES_NOT_KNOW_ADAPTER;

    @ArchTest
    static final ArchRule domain은_스프링과_JPA를_모른다 = BoundaryRules.DOMAIN_DOES_NOT_KNOW_TECHNOLOGY;
}
