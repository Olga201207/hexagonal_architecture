package com.example.inventory.chapter11.adjustmentreason.withservice.adapter.in.web;

import com.example.inventory.chapter11.adjustmentreason.withservice.domain.AdjustmentReason;

/** 도메인 모델은 포트까지만 쓴다. API 응답은 따로 두어 필드가 늘어도 밖으로 새지 않는다. */
record AdjustmentReasonResponse(String code, String label) {

    static AdjustmentReasonResponse from(AdjustmentReason reason) {
        return new AdjustmentReasonResponse(reason.code(), reason.label());
    }
}
