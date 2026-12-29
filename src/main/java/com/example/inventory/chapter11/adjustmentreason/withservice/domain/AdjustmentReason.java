package com.example.inventory.chapter11.adjustmentreason.withservice.domain;

import java.util.regex.Pattern;

/** 재고 수량을 고칠 때 고르는 사유. 예: DAMAGED(파손). */
public record AdjustmentReason(String code, String label) {

    public static final String CODE_REGEXP = "[A-Z_]{1,32}";

    /** 재고 실사가 차이를 자동으로 반영할 때 쓰는 사유. 지우면 실사가 멈춘다. */
    private static final String USED_BY_STOCK_COUNT = "COUNT_DIFF";

    private static final Pattern CODE_FORMAT = Pattern.compile(CODE_REGEXP);

    public AdjustmentReason {
        if (code == null || !CODE_FORMAT.matcher(code).matches()) {
            throw new IllegalArgumentException("사유 코드는 대문자와 밑줄 1~32자여야 합니다: " + code);
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("사유 이름은 필수입니다.");
        }
    }

    public void ensureDeletable() {
        if (code.equals(USED_BY_STOCK_COUNT)) {
            throw new AdjustmentReasonInUseException(code);
        }
    }
}
