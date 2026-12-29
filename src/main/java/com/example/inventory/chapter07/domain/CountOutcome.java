package com.example.inventory.chapter07.domain;

/** 장부 수량과 실제로 센 수량을 비교한 결과. */
public enum CountOutcome {
    /** 같아서 바꾸지 않았다. */
    MATCHED,
    /** 차이가 작아 센 수량으로 고쳤다. */
    ADJUSTED,
    /** 차이가 커서 고치지 않았다. 잘못 셌을 수 있으니 다시 세야 한다. */
    RECOUNT_REQUIRED
}
