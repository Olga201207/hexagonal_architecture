package com.example.inventory.chapter11.adjustmentreason.withservice.adapter.in.web;

import com.example.inventory.chapter11.adjustmentreason.withservice.application.port.in.ManageAdjustmentReasonsUseCase;
import com.example.inventory.chapter11.adjustmentreason.withservice.domain.AdjustmentReason;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/withservice/adjustment-reasons")
class AdjustmentReasonController {

    private static final String CODE_MESSAGE = "영문 대문자와 밑줄로 1~32자여야 합니다.";

    private final ManageAdjustmentReasonsUseCase manageAdjustmentReasons;

    AdjustmentReasonController(ManageAdjustmentReasonsUseCase manageAdjustmentReasons) {
        this.manageAdjustmentReasons = manageAdjustmentReasons;
    }

    @GetMapping
    List<AdjustmentReasonResponse> findAll() {
        return manageAdjustmentReasons.findAll().stream().map(AdjustmentReasonResponse::from).toList();
    }

    @PutMapping("/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void save(
            @PathVariable("code")
            @Pattern(regexp = AdjustmentReason.CODE_REGEXP, message = CODE_MESSAGE) String code,
            @Valid @RequestBody SaveAdjustmentReasonRequest request
    ) {
        manageAdjustmentReasons.save(new AdjustmentReason(code, request.label()));
    }

    @DeleteMapping("/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(
            @PathVariable("code")
            @Pattern(regexp = AdjustmentReason.CODE_REGEXP, message = CODE_MESSAGE) String code
    ) {
        manageAdjustmentReasons.delete(code);
    }
}
