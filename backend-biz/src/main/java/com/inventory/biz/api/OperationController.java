package com.inventory.biz.api;

import com.inventory.biz.domain.replenish.SuggestionConfirmService;
import com.inventory.biz.infra.mapper.OperationStepRecord;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/operations")
public class OperationController {
    private final SuggestionConfirmService confirmService;

    public OperationController(SuggestionConfirmService confirmService) {
        this.confirmService = confirmService;
    }

    @GetMapping("/{stepId}")
    public ApiResponse<OperationStepRecord> detail(@PathVariable String stepId) {
        return ApiResponse.ok(confirmService.getStep(stepId));
    }
}
