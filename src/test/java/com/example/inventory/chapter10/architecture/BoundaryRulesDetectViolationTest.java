package com.example.inventory.chapter10.architecture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** com.example.violation.chapter10의 잘못된 코드를 각 규칙이 실제로 잡아내는지 검사한다. */
class BoundaryRulesDetectViolationTest {

    private static final JavaClasses VIOLATIONS =
            new ClassFileImporter().importPackages("com.example.violation.chapter10");

    @ParameterizedTest(name = "{0}")
    @MethodSource("violations")
    void 규칙을_어긴_클래스를_찾아낸다(String violatingClass, ArchRule rule) {
        var result = rule.evaluate(VIOLATIONS);

        assertThat(result.hasViolation()).isTrue();
        assertThat(result.getFailureReport().getDetails())
                .anyMatch(detail -> detail.contains(violatingClass));
    }

    static Stream<Arguments> violations() {
        return Stream.of(
                arguments("DomainUsingAdapter", BoundaryRules.DOMAIN_DOES_NOT_KNOW_OUTER_LAYERS),
                arguments("DomainUsingJpa", BoundaryRules.DOMAIN_DOES_NOT_KNOW_TECHNOLOGY),
                arguments("ServiceUsingAdapter", BoundaryRules.APPLICATION_DOES_NOT_KNOW_ADAPTER),
                arguments("ReplenishmentReadingStockDomain", BoundaryRules.REPLENISHMENT_USES_ONLY_PUBLISHED_STOCK),
                arguments("StockCallingReplenishment", BoundaryRules.FEATURES_HAVE_NO_CYCLE),
                arguments("ReplenishmentCallingStock", BoundaryRules.FEATURES_HAVE_NO_CYCLE));
    }
}
