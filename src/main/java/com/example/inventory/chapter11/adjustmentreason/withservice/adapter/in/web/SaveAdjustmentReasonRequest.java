package com.example.inventory.chapter11.adjustmentreason.withservice.adapter.in.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record SaveAdjustmentReasonRequest(
        @NotBlank(message = "필수입니다.")
        @Size(max = 50, message = "50자 이하여야 합니다.") String label
) {
}
