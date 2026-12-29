package com.example.inventory.chapter05.adapter.in.web;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/** 파라미터 제약이 없는 컨트롤러는 다른 예외를 던진다. 그때도 응답 모양이 같은지 확인한다. */
class WebExceptionHandlerTest {

    private final MockMvcTester mvc = MockMvcTester.of(
            List.of(new BodyOnlyController()),
            builder -> builder.setControllerAdvice(new WebExceptionHandler())
                    .setMessageConverters(new JacksonJsonHttpMessageConverter())
                    .build());

    @Test
    void 본문만_검증하는_컨트롤러도_필드별_오류를_반환한다() {
        assertThat(mvc.post().uri("/body-only").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .hasStatus(HttpStatus.BAD_REQUEST)
                .bodyJson().extractingPath("$.errors[0].field").isEqualTo("name");
    }

    @RestController
    static class BodyOnlyController {

        @PostMapping("/body-only")
        void post(@Valid @RequestBody Body body) {
        }
    }

    record Body(@NotNull String name) {
    }
}
