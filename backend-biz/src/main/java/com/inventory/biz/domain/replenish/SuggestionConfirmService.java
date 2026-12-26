package com.inventory.biz.domain.replenish;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.biz.domain.BizException;
import com.inventory.biz.domain.Ids;
import com.inventory.biz.domain.ledger.InventoryLedgerService;
import com.inventory.biz.infra.mapper.OperationStepMapper;
import com.inventory.biz.infra.mapper.OperationStepRecord;
import com.inventory.biz.infra.mapper.StockMapper;
import com.inventory.biz.infra.mapper.StockRecord;
import com.inventory.biz.infra.mapper.SuggestionItemRecord;
import com.inventory.biz.infra.mapper.SuggestionMapper;
import com.inventory.biz.infra.mapper.SuggestionRecord;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class SuggestionConfirmService {
    private final SuggestionMapper suggestionMapper;
    private final StockMapper stockMapper;
    private final OperationStepMapper operationStepMapper;
    private final InventoryLedgerService ledgerService;
    private final ObjectMapper objectMapper;

    public SuggestionConfirmService(SuggestionMapper suggestionMapper,
                                    StockMapper stockMapper,
                                    OperationStepMapper operationStepMapper,
                                    InventoryLedgerService ledgerService,
                                    ObjectMapper objectMapper) {
        this.suggestionMapper = suggestionMapper;
        this.stockMapper = stockMapper;
        this.operationStepMapper = operationStepMapper;
        this.ledgerService = ledgerService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ConfirmResult confirm(String suggestionNo) {
        String key = Ids.idempotencyKey(suggestionNo);
        OperationStepRecord existed = operationStepMapper.findByIdempotencyKey(key);
        if (existed != null && "SUCCESS".equals(existed.getStatus())) {
            ConfirmResult result = fromJson(existed.getResultJson());
            result.setAlreadyExecuted(true);
            return result;
        }

        SuggestionRecord suggestion = suggestionMapper.lockByNo(suggestionNo);
        if (suggestion == null) {
            throw new BizException("SUGGESTION_NOT_FOUND", "建议单不存在");
        }
        if ("EXECUTED".equals(suggestion.getStatus())) {
            OperationStepRecord success = operationStepMapper.findByIdempotencyKey(key);
            if (success != null && success.getResultJson() != null) {
                ConfirmResult result = fromJson(success.getResultJson());
                result.setAlreadyExecuted(true);
                return result;
            }
        }
        if ("CANCELLED".equals(suggestion.getStatus())) {
            throw new BizException("SUGGESTION_CANCELLED", "建议单已取消，不能执行");
        }
        if (!"PENDING_CONFIRM".equals(suggestion.getStatus()) && !"FAILED".equals(suggestion.getStatus())) {
            throw new BizException("INVALID_PARAM", "当前建议单状态不可确认");
        }

        String stepId = existed != null ? existed.getStepId() : Ids.stepId();
        if (existed == null) {
            OperationStepRecord step = new OperationStepRecord();
            step.setStepId(stepId);
            step.setSuggestionNo(suggestionNo);
            step.setIdempotencyKey(key);
            step.setStatus("INIT");
            step.setRequestJson(toJson(Map.of("suggestionNo", suggestionNo, "source", "BUTTON")));
            try {
                operationStepMapper.insert(step);
            } catch (DuplicateKeyException ex) {
                OperationStepRecord raced = operationStepMapper.findByIdempotencyKey(key);
                if (raced != null && "SUCCESS".equals(raced.getStatus())) {
                    ConfirmResult result = fromJson(raced.getResultJson());
                    result.setAlreadyExecuted(true);
                    return result;
                }
                throw ex;
            }
        }

        List<SuggestionItemRecord> items = suggestionMapper.listItems(suggestion.getId());
        if (items.isEmpty()) {
            throw new BizException("SUGGESTION_EMPTY", "建议单明细为空");
        }

        ConfirmResult result = new ConfirmResult();
        result.setSuggestionNo(suggestionNo);
        result.setStepId(stepId);
        result.setAlreadyExecuted(false);
        List<ConfirmResult.ConfirmItem> confirmItems = new ArrayList<>();
        for (SuggestionItemRecord item : items) {
            StockRecord stock = stockMapper.lockBySkuId(item.getSkuId());
            int before = stock.getSellableQty();
            int after = before + item.getSuggestQty();
            stockMapper.updateQty(item.getSkuId(), after);
            ledgerService.write(item.getSkuId(), item.getSkuCode(), "REPLENISH", before, item.getSuggestQty(), after,
                    suggestionNo, stepId, "BUTTON");
            ConfirmResult.ConfirmItem confirmItem = new ConfirmResult.ConfirmItem();
            confirmItem.setSkuCode(item.getSkuCode());
            confirmItem.setQtyBefore(before);
            confirmItem.setQtyDelta(item.getSuggestQty());
            confirmItem.setQtyAfter(after);
            confirmItems.add(confirmItem);
        }
        result.setItems(confirmItems);
        suggestionMapper.updateStatus(suggestionNo, "EXECUTED", true, false);
        operationStepMapper.markSuccess(stepId, toJson(result));
        return result;
    }

    public OperationStepRecord getStep(String stepId) {
        OperationStepRecord record = operationStepMapper.findByStepId(stepId);
        if (record == null) {
            throw new BizException("SUGGESTION_NOT_FOUND", "执行步骤不存在");
        }
        return record;
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    private ConfirmResult fromJson(String json) {
        try {
            return objectMapper.readValue(json, ConfirmResult.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }
}
