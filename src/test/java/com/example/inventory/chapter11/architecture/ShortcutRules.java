package com.example.inventory.chapter11.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

/** 기록해 둔 곳에서만 지름길을 허용한다. 허용할 패키지를 바꿀 때는 docs/adr의 기록도 함께 바꾼다. */
final class ShortcutRules {

    /** 지름길을 허용하는 패키지를 넘긴다. */
    static ArchRule incomingPortIsSkippedOnlyIn(String allowedPackage) {
        return noClasses()
                .that().resideInAPackage("..adapter.in..").and().resideOutsideOfPackage(allowedPackage)
                .should().dependOnClassesThat(JavaClass.Predicates.resideInAPackage("..application..")
                        .and(JavaClass.Predicates.resideOutsideOfPackage("..application.port.in..")))
                .because("인커밍 포트 생략은 docs/adr/0001에 기록한 곳에서만 허용한다");
    }

    /** 지름길을 허용하는 패키지를 넘긴다. */
    static ArchRule serviceIsSkippedOnlyIn(String allowedPackage) {
        return noClasses()
                .that().resideInAPackage("..adapter.out..").and().resideOutsideOfPackage(allowedPackage)
                .should().dependOnClassesThat().resideInAPackage("..application.port.in..")
                .because("서비스 생략은 docs/adr/0003에 기록한 곳에서만 허용한다");
    }

    static final ArchRule SERVICE_HAS_ONE_ENTRY_POINT = classes()
            .that().haveSimpleNameEndingWith("Service")
            .should(haveOnePublicMethod())
            .because("서비스에 진입점이 늘면 인커밍 포트를 되살리기로 했다(docs/adr/0001의 그만둘 조건)");

    private static ArchCondition<JavaClass> haveOnePublicMethod() {
        return new ArchCondition<>("public 메서드를 하나만 가진다") {
            @Override
            public void check(JavaClass type, ConditionEvents events) {
                long count = type.getMethods().stream()
                        .filter(method -> method.getModifiers().contains(JavaModifier.PUBLIC))
                        .count();
                events.add(new SimpleConditionEvent(
                        type, count == 1, type.getName() + "의 public 메서드는 " + count + "개다"));
            }
        };
    }

    private ShortcutRules() {
    }
}
