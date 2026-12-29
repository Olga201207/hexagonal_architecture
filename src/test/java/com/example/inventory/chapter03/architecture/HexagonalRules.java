package com.example.inventory.chapter03.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.lang.ArchRule;

/** 실제 코드와 일부러 규칙을 어긴 코드에 똑같이 적용할 수 있도록 규칙만 모아 둔다. */
final class HexagonalRules {

    static final ArchRule DOMAIN_DEPENDS_ONLY_ON_JAVA = classes()
            .that().resideInAPackage("..domain..")
            .should().onlyDependOnClassesThat().resideInAnyPackage("..domain..", "java..");

    static final ArchRule APPLICATION_DOES_NOT_DEPEND_ON_ADAPTER = noClasses()
            .that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAPackage("..adapter..");

    // 트랜잭션과 빈 등록 애너테이션만 허용하고 웹과 영속성 기술은 막는다.
    static final ArchRule APPLICATION_USES_ONLY_ALLOWED_TECHNOLOGY = classes()
            .that().resideInAPackage("..application..")
            .should().onlyDependOnClassesThat().resideInAnyPackage(
                    "..application..", "..domain..", "..adapter..", "java..",
                    "org.springframework.stereotype..",
                    "org.springframework.transaction.annotation..")
            .as("application은 스프링에서 stereotype과 transaction.annotation만 사용한다");

    static final ArchRule PORTS_DO_NOT_DEPEND_ON_SERVICE = noClasses()
            .that().resideInAPackage("..application.port..")
            .should().dependOnClassesThat().resideInAPackage("..application.service..");

    static final ArchRule INCOMING_ADAPTER_USES_ONLY_INCOMING_PORT = noClasses()
            .that().resideInAPackage("..adapter.in..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..application.port.out..", "..application.service..", "..adapter.out..");

    static final ArchRule OUTGOING_ADAPTER_USES_ONLY_OUTGOING_PORT = noClasses()
            .that().resideInAPackage("..adapter.out..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..application.port.in..", "..application.service..", "..adapter.in..");

    static final ArchRule IMPLEMENTATIONS_ARE_PACKAGE_PRIVATE = classes()
            .that().resideInAnyPackage("..application.service..", "..adapter..")
            .and().areTopLevelClasses()
            .should().bePackagePrivate();

    private HexagonalRules() {
    }
}
