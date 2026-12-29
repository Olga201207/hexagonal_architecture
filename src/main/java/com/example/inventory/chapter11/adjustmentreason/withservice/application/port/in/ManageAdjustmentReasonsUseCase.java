package com.example.inventory.chapter11.adjustmentreason.withservice.application.port.in;

import com.example.inventory.chapter11.adjustmentreason.withservice.domain.AdjustmentReason;
import java.util.List;

/** 의도한 지름길: 도메인 모델을 입력과 출력으로 그대로 쓴다. 이유와 그만둘 조건은 docs/adr/0004에 있다. */
public interface ManageAdjustmentReasonsUseCase {

    List<AdjustmentReason> findAll();

    /** 같은 코드가 있으면 이름을 바꾸고, 없으면 새로 만든다. */
    void save(AdjustmentReason reason);

    /** 없는 코드를 지워도 오류가 아니다. */
    void delete(String code);
}
