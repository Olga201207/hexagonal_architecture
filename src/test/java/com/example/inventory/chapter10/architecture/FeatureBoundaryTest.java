package com.example.inventory.chapter10.architecture;

import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** 재고와 보충 발주, 두 기능 사이의 경계를 검사한다. */
@AnalyzeClasses(packages = "com.example.inventory.chapter10", importOptions = DoNotIncludeTests.class)
class FeatureBoundaryTest {

    @ArchTest
    static final ArchRule 기능끼리_서로_의존하지_않는다 = BoundaryRules.FEATURES_HAVE_NO_CYCLE;

    @ArchTest
    static final ArchRule 보충_발주는_재고가_공개한_것만_쓴다 = BoundaryRules.REPLENISHMENT_USES_ONLY_PUBLISHED_STOCK;
}
