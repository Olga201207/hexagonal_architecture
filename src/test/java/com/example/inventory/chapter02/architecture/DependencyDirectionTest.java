package com.example.inventory.chapter02.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static org.assertj.core.api.Assertions.assertThat;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.EvaluationResult;
import org.junit.jupiter.api.Test;

/** 같은 두 규칙을 역전 전, 고치다 만 두 상태, 역전 후에 적용해 어디서 무엇이 풀리는지 비교한다. */
class DependencyDirectionTest {

    private static final String AFTER = "com.example.inventory.chapter02";
    private static final String BEFORE = "com.example.violation.chapter02";

    private static final ArchRule 안쪽은_어댑터를_모른다 = noClasses()
            .that().resideInAnyPackage("..domain..", "..application..")
            .should().dependOnClassesThat().resideInAPackage("..adapter..");

    @Test
    void 역전_전에는_도메인이_외부_API_클라이언트에_의존한다() {
        EvaluationResult result = 안쪽은_어댑터를_모른다.evaluate(before("direct"));

        assertThat(result.getFailureReport().getDetails())
                .anyMatch(detail -> detail.contains("ReorderPlanner") && detail.contains("ForecastApiClient"))
                .anyMatch(detail -> detail.contains("ReorderPlanner") && detail.contains("ForecastApiResponse"));
    }

    @Test
    void 모델만_도메인으로_옮기면_위반은_남고_순환이_새로_생긴다() {
        assertThat(순환이_없다(BEFORE + ".direct").evaluate(before("direct")).hasViolation()).isFalse();

        assertThat(안쪽은_어댑터를_모른다.evaluate(before("modelmoved")).hasViolation()).isTrue();
        assertThat(순환이_없다(BEFORE + ".modelmoved").evaluate(before("modelmoved")).hasViolation()).isTrue();
    }

    @Test
    void 인터페이스를_구현_옆에_두면_의존_방향이_바뀌지_않는다() {
        EvaluationResult result = 안쪽은_어댑터를_모른다.evaluate(before("interfaceoutside"));

        assertThat(result.hasViolation()).isTrue();
    }

    @Test
    void 인터페이스를_안쪽에_두면_두_규칙을_모두_지킨다() {
        JavaClasses after = new ClassFileImporter().withImportOption(new DoNotIncludeTests()).importPackages(AFTER);

        안쪽은_어댑터를_모른다.check(after);
        순환이_없다(AFTER).check(after);
    }

    private static JavaClasses before(String stage) {
        return new ClassFileImporter().importPackages(BEFORE + "." + stage);
    }

    /** domain, application, adapter를 한 덩어리씩으로 보고 서로 물고 물리는지 검사한다. */
    private static ArchRule 순환이_없다(String root) {
        return slices().matching(root + ".(*)..").should().beFreeOfCycles();
    }
}
