package com.example.inventory.chapter10.module;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.SpringBootVersion;
import org.springframework.util.FileSystemUtils;

/**
 * 10장 코드를 core와 adapter 모듈로 나눠 컴파일한다.
 * 저장소의 구조는 바꾸지 않고, build 디렉터리에 복사한 작은 Gradle 빌드가 같은 소스를 읽는다.
 */
@Tag("integration")
class ModuleBoundaryTest {

    private static final Path REPOSITORY = Path.of("").toAbsolutePath();
    private static final Path MODULES = REPOSITORY.resolve("build/chapter10-modules");

    @BeforeAll
    static void 모듈_빌드를_복사한다() throws IOException {
        FileSystemUtils.deleteRecursively(MODULES);
        FileSystemUtils.copyRecursively(REPOSITORY.resolve("src/test/resources/chapter10/modules"), MODULES);
    }

    @Test
    void 경계를_지킨_코드는_두_모듈로_나눠도_컴파일된다() throws Exception {
        var result = gradle(":adapter:compileJava");

        assertThat(result.exitCode()).as(result.output()).isZero();
        assertThat(MODULES.resolve("core/build/classes")).isNotEmptyDirectory();
        assertThat(MODULES.resolve("adapter/build/classes")).isNotEmptyDirectory();
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
            "CoreUsingAdapter, com.example.inventory.chapter10.stock.adapter.out.persistence",
            "CoreUsingJpa, jakarta.persistence"
    })
    void core가_몰라야_할_것을_import하면_컴파일되지_않는다(String violation, String missingPackage) throws Exception {
        var result = gradle(":core:compileJava", "-Pviolation=" + violation);

        assertThat(result.exitCode()).isNotZero();
        assertThat(result.output())
                .contains(violation + ".java")
                .contains("package " + missingPackage + " does not exist");
    }

    private static Result gradle(String... arguments) throws IOException, InterruptedException {
        var windows = System.getProperty("os.name").startsWith("Windows");
        var command = new ArrayList<>(List.of(
                REPOSITORY.resolve(windows ? "gradlew.bat" : "gradlew").toString(),
                "--project-dir", MODULES.toString(),
                "--console=plain",
                "-Duser.language=en", // 컴파일 오류 문구를 언어 설정과 관계없이 비교한다.
                "-PsourceRoot=" + REPOSITORY,
                "-PspringBootVersion=" + SpringBootVersion.getVersion()));
        command.addAll(List.of(arguments));

        var builder = new ProcessBuilder(command).redirectErrorStream(true);
        builder.environment().put("JAVA_HOME", System.getProperty("java.home"));
        var process = builder.start();
        var output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        return new Result(process.waitFor(), output);
    }

    private record Result(int exitCode, String output) {
    }
}
