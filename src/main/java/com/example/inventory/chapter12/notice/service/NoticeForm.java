package com.example.inventory.chapter12.notice.service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** 등록과 수정에 함께 쓰는 입력. 웹의 요청 본문을 겸하므로 Command로 옮겨 담는 단계가 없다. */
public record NoticeForm(
        @NotBlank(message = "필수입니다.")
        @Size(max = 100, message = "100자까지입니다.") String title,

        @NotBlank(message = "필수입니다.")
        @Size(max = 2000, message = "2,000자까지입니다.") String body,

        @NotNull(message = "필수입니다.") LocalDate expiresOn
) {
}
