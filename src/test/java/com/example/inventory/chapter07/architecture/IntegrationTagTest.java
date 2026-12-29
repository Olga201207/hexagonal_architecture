package com.example.inventory.chapter07.architecture;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static org.assertj.core.api.Assertions.assertThat;

import com.example.violation.chapter07.UntaggedIntegrationTest;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaAnnotation;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestTemplate;

/** 태그를 빠뜨린 통합 테스트가 unitTest에 섞이지 않게 한다. 모든 장의 테스트를 검사한다. */
@AnalyzeClasses(packages = "com.example.inventory", importOptions = ImportOption.OnlyIncludeTests.class)
class IntegrationTagTest {

    @ArchTest
    static final ArchRule 스프링이나_컨테이너를_띄우는_테스트에는_integration_태그가_있다 = classes()
            .that(haveTestMethods()).and(startSpringOrContainers())
            .should().beAnnotatedWith(integrationTag());

    @Test
    void 태그를_빠뜨린_테스트를_찾아낸다() {
        var result = 스프링이나_컨테이너를_띄우는_테스트에는_integration_태그가_있다
                .evaluate(new ClassFileImporter().importClasses(UntaggedIntegrationTest.class));

        assertThat(result.hasViolation()).isTrue();
        assertThat(result.getFailureReport().getDetails()).anyMatch(detail -> detail.contains("UntaggedIntegrationTest"));
    }

    private static DescribedPredicate<JavaClass> haveTestMethods() {
        return describe("테스트 메서드가 있는 클래스", type -> type.getMethods().stream()
                .anyMatch(method -> method.isAnnotatedWith(Test.class) || method.isMetaAnnotatedWith(TestTemplate.class)));
    }

    private static DescribedPredicate<JavaClass> startSpringOrContainers() {
        return describe("스프링 테스트 지원이나 Testcontainers를 쓰는 클래스", type ->
                type.getDirectDependenciesFromSelf().stream()
                        .map(dependency -> dependency.getTargetClass().getPackageName())
                        .anyMatch(name -> name.startsWith("org.springframework.test.context")
                                || name.startsWith("org.springframework.boot.test.context")
                                || name.startsWith("org.testcontainers")));
    }

    private static DescribedPredicate<JavaAnnotation<?>> integrationTag() {
        return describe("@Tag(\"integration\")", annotation -> annotation.getRawType().isEquivalentTo(Tag.class)
                && annotation.get("value").filter("integration"::equals).isPresent());
    }
}
