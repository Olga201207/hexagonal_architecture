package com.example.inventory.chapter08.mapstruct;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mapstruct.ap.MappingProcessor;

/** 응답에 필드를 더하고 채우지 않으면 컴파일이 실패하는지, 작은 매퍼를 직접 컴파일해 확인한다. */
class UnmappedFieldTest {

    @TempDir
    private Path output;

    @Test
    void 채우지_못한_필드는_컴파일_오류가_된다() {
        assertThat(compileErrors("String name", "String name, String alias"))
                .singleElement().asString().contains("Unmapped target property: \"alias\"");
    }

    @Test
    void 모든_필드를_채우면_컴파일된다() {
        assertThat(compileErrors("String name, String alias", "String name, String alias")).isEmpty();
    }

    /** 원본에만 있는 필드는 기본 설정에서 오류도 경고도 아니다. 응답에서 빠진 것을 알려 주지 않는다. */
    @Test
    void 원본에만_있는_필드는_잡지_못한다() {
        assertThat(compileErrors("String name, String alias", "String name")).isEmpty();
    }

    private List<String> compileErrors(String resultFields, String responseFields) {
        String source = """
                import org.mapstruct.Mapper;
                import org.mapstruct.ReportingPolicy;

                @Mapper(unmappedTargetPolicy = ReportingPolicy.ERROR)
                interface SampleMapper {
                    Response toResponse(Result result);
                }

                record Result(%s) {
                }

                record Response(%s) {
                }
                """.formatted(resultFields, responseFields);
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        List<String> options = List.of(
                "-d", output.toString(), "-classpath", System.getProperty("java.class.path"));
        JavaCompiler.CompilationTask task = compiler.getTask(
                null, null, diagnostics, options, null, List.of(new SourceText(source)));
        task.setProcessors(List.of(new MappingProcessor()));
        task.call();
        return diagnostics.getDiagnostics().stream()
                .filter(diagnostic -> diagnostic.getKind() == Diagnostic.Kind.ERROR)
                .map(diagnostic -> diagnostic.getMessage(Locale.ENGLISH))
                .toList();
    }

    private static class SourceText extends SimpleJavaFileObject {

        private final String source;

        SourceText(String source) {
            super(URI.create("string:///SampleMapper.java"), Kind.SOURCE);
            this.source = source;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return source;
        }
    }
}
