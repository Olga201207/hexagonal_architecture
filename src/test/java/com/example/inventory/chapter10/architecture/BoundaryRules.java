package com.example.inventory.chapter10.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.lang.ArchRule;

/** 실제 코드와 일부러 규칙을 어긴 코드에 똑같이 적용할 수 있도록 규칙만 모아 둔다. */
final class BoundaryRules {

    static final ArchRule DOMAIN_DOES_NOT_KNOW_OUTER_LAYERS = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("..application..", "..adapter..");

    static final ArchRule APPLICATION_DOES_NOT_KNOW_ADAPTER = noClasses()
            .that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAPackage("..adapter..");

    // 8장의 nomapping은 도메인 모델을 JPA 엔티티로 함께 쓰는 전략이다. 예외는 여기 한 곳에만 적는다.
    static final ArchRule DOMAIN_DOES_NOT_KNOW_TECHNOLOGY = noClasses()
            .that().resideInAPackage("..domain..")
            .and().resideOutsideOfPackage("..chapter08.nomapping..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta.persistence..", "org.hibernate..");

    static final ArchRule FEATURES_HAVE_NO_CYCLE = slices()
            .matching("..chapter10.(*)..")
            .should().beFreeOfCycles();

    // 인커밍 포트와 이벤트만 공개한다. 자바의 public만으로는 "이 기능 안에서만 public"을 표현할 수 없다.
    static final ArchRule REPLENISHMENT_USES_ONLY_PUBLISHED_STOCK = noClasses()
            .that().resideInAPackage("..chapter10.replenishment..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "..chapter10.stock.domain..",
                    "..chapter10.stock.application.port.out..",
                    "..chapter10.stock.application.service..",
                    "..chapter10.stock.adapter..");

    private BoundaryRules() {
    }
}
