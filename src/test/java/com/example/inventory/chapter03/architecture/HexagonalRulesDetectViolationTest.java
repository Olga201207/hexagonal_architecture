package com.example.inventory.chapter03.architecture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchRule;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/** com.example.violation.chapter03의 잘못된 코드를 각 규칙이 실제로 잡아내는지 검사한다. */
class HexagonalRulesDetectViolationTest {

    private static final JavaClasses VIOLATIONS = new ClassFileImporter().importPackages("com.example.violation.chapter03");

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
                arguments("DomainUsingAdapter", HexagonalRules.DOMAIN_DEPENDS_ONLY_ON_JAVA),
                arguments("DomainUsingSpring", HexagonalRules.DOMAIN_DEPENDS_ONLY_ON_JAVA),
                arguments("ServiceUsingAdapter", HexagonalRules.APPLICATION_DOES_NOT_DEPEND_ON_ADAPTER),
                arguments("ServiceUsingWebTechnology", HexagonalRules.APPLICATION_USES_ONLY_ALLOWED_TECHNOLOGY),
                arguments("PortUsingService", HexagonalRules.PORTS_DO_NOT_DEPEND_ON_SERVICE),
                arguments("ControllerUsingOutgoingPort", HexagonalRules.INCOMING_ADAPTER_USES_ONLY_INCOMING_PORT),
                arguments("PersistenceUsingIncomingPort", HexagonalRules.OUTGOING_ADAPTER_USES_ONLY_OUTGOING_PORT),
                arguments("PublicPersistenceAdapter", HexagonalRules.IMPLEMENTATIONS_ARE_PACKAGE_PRIVATE));
    }
}
