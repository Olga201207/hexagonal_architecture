package com.example.inventory.chapter03.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** 실제 코드가 규칙을 지키는지 검사한다. */
@AnalyzeClasses(packages = "com.example.inventory.chapter03", importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTest {

    @ArchTest
    static final ArchRule domain은_자바에만_의존한다 = HexagonalRules.DOMAIN_DEPENDS_ONLY_ON_JAVA;

    @ArchTest
    static final ArchRule application은_adapter에_의존하지_않는다 =
            HexagonalRules.APPLICATION_DOES_NOT_DEPEND_ON_ADAPTER;

    @ArchTest
    static final ArchRule application은_허용한_기술만_사용한다 =
            HexagonalRules.APPLICATION_USES_ONLY_ALLOWED_TECHNOLOGY;

    @ArchTest
    static final ArchRule port는_service에_의존하지_않는다 = HexagonalRules.PORTS_DO_NOT_DEPEND_ON_SERVICE;

    @ArchTest
    static final ArchRule 인커밍_어댑터는_인커밍_포트만_사용한다 =
            HexagonalRules.INCOMING_ADAPTER_USES_ONLY_INCOMING_PORT;

    @ArchTest
    static final ArchRule 아웃고잉_어댑터는_아웃고잉_포트만_사용한다 =
            HexagonalRules.OUTGOING_ADAPTER_USES_ONLY_OUTGOING_PORT;

    @ArchTest
    static final ArchRule 구현체는_package_private이다 = HexagonalRules.IMPLEMENTATIONS_ARE_PACKAGE_PRIVATE;
}
