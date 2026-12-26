package com.inventory.biz.domain.replenish;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.biz.domain.BizException;
import com.inventory.biz.domain.Ids;
import com.inventory.biz.domain.QueryParams;
import com.inventory.biz.domain.catalog.HotLowStockQueryService;
import com.inventory.biz.domain.catalog.SkuView;
import com.inventory.biz.infra.mapper.SkuMapper;
import com.inventory.biz.infra.mapper.SkuRow;
import com.inventory.biz.infra.mapper.SuggestionItemRecord;
import com.inventory.biz.infra.mapper.SuggestionMapper;
import com.inventory.biz.infra.mapper.SuggestionRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class SuggestionAppService {
    private final HotLowStockQueryService queryService;
    private final ReplenishCalculator calculator;
    private final SuggestionMapper suggestionMapper;
    private final SkuMapper skuMapper;
    private final ObjectMapper objectMapper;

    public SuggestionAppService(HotLowStockQueryService queryService,
                                ReplenishCalculator calculator,
                                SuggestionMapper suggestionMapper,
                                SkuMapper skuMapper,
                                ObjectMapper objectMapper) {
        this.queryService = queryService;
        this.calculator = calculator;
        this.suggestionMapper = suggestionMapper;
        this.skuMapper = skuMapper;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public SuggestionView create(QueryParams params, String source, String conversationId, String runId) {
        List<SkuView> candidates = queryService.listHotLowStock(params);
        List<SuggestionItemRecord> items = new ArrayList<>();
        List<SuggestionItemView> views = new ArrayList<>();
        for (SkuView sku : candidates) {
            int suggestQty = calculator.suggestQty(sku.getSellableQty(), sku.getAvgDailySales(), params.getCoverDays());
            if (suggestQty <= 0) {
                continue;
            }
            SkuRow row = skuMapper.findByCode(sku.getSkuCode(), params.getSalesWindowDays() - 1);
            SuggestionItemRecord item = new SuggestionItemRecord();
            item.setSkuId(row.getSkuId());
            item.setSkuCode(sku.getSkuCode());
            item.setSalesQty(sku.getWindowSales());
            item.setAvgDailySales(sku.getAvgDailySales());
            item.setStockBefore(sku.getSellableQty());
            item.setCoverDaysBefore(sku.getCoverDays());
            item.setSuggestQty(suggestQty);
            item.setStockAfterExpected(sku.getSellableQty() + suggestQty);
            items.add(item);

            SuggestionItemView view = new SuggestionItemView();
            view.setSkuCode(item.getSkuCode());
            view.setSalesQty(item.getSalesQty());
            view.setAvgDailySales(item.getAvgDailySales());
            view.setStockBefore(item.getStockBefore());
            view.setCoverDaysBefore(item.getCoverDaysBefore());
            view.setSuggestQty(item.getSuggestQty());
            view.setStockAfterExpected(item.getStockAfterExpected());
            views.add(view);
        }
        if (items.isEmpty()) {
            throw new BizException("SUGGESTION_EMPTY", "当前高销商品库存充足，无需补货");
        }

        SuggestionView payload = new SuggestionView();
        payload.setSalesWindowDays(params.getSalesWindowDays());
        payload.setTopN(params.getTopN());
        payload.setCoverDays(params.getCoverDays());
        payload.setSource(source);
        payload.setConversationId(conversationId);
        payload.setRunId(runId);
        payload.setItems(views);
        payload.setStatus("PENDING_CONFIRM");

        String suggestionNo = Ids.suggestionNo(suggestionMapper.countToday() + 1);
        payload.setSuggestionNo(suggestionNo);

        SuggestionRecord record = new SuggestionRecord();
        record.setSuggestionNo(suggestionNo);
        record.setRunId(runId);
        record.setConversationId(conversationId);
        record.setSource(source);
        record.setStatus("PENDING_CONFIRM");
        record.setSalesWindowDays(params.getSalesWindowDays());
        record.setTopN(params.getTopN());
        record.setCoverDays(params.getCoverDays());
        record.setPayloadJson(toJson(payload));
        suggestionMapper.insert(record);
        for (SuggestionItemRecord item : items) {
            item.setSuggestionId(record.getId());
            suggestionMapper.insertItem(item);
        }
        return get(suggestionNo);
    }

    public SuggestionView get(String suggestionNo) {
        SuggestionRecord record = suggestionMapper.findByNo(suggestionNo);
        if (record == null) {
            throw new BizException("SUGGESTION_NOT_FOUND", "建议单不存在");
        }
        return toView(record);
    }

    public List<SuggestionView> list() {
        List<SuggestionView> result = new ArrayList<>();
        for (SuggestionRecord record : suggestionMapper.listAll()) {
            result.add(toView(record));
        }
        return result;
    }

    @Transactional
    public SuggestionView cancel(String suggestionNo) {
        SuggestionRecord record = suggestionMapper.lockByNo(suggestionNo);
        if (record == null) {
            throw new BizException("SUGGESTION_NOT_FOUND", "建议单不存在");
        }
        if (!"PENDING_CONFIRM".equals(record.getStatus())) {
            throw new BizException("INVALID_PARAM", "只有待确认建议单可以取消");
        }
        suggestionMapper.updateStatus(suggestionNo, "CANCELLED", false, true);
        return get(suggestionNo);
    }

    private SuggestionView toView(SuggestionRecord record) {
        SuggestionView view = new SuggestionView();
        view.setSuggestionNo(record.getSuggestionNo());
        view.setStatus(record.getStatus());
        view.setSource(record.getSource());
        view.setSalesWindowDays(record.getSalesWindowDays());
        view.setTopN(record.getTopN());
        view.setCoverDays(record.getCoverDays());
        view.setConversationId(record.getConversationId());
        view.setRunId(record.getRunId());
        view.setCreatedAt(record.getCreatedAt());
        List<SuggestionItemView> items = new ArrayList<>();
        for (SuggestionItemRecord item : suggestionMapper.listItems(record.getId())) {
            SuggestionItemView itemView = new SuggestionItemView();
            itemView.setSkuCode(item.getSkuCode());
            itemView.setSalesQty(item.getSalesQty());
            itemView.setAvgDailySales(item.getAvgDailySales());
            itemView.setStockBefore(item.getStockBefore());
            itemView.setCoverDaysBefore(item.getCoverDaysBefore());
            itemView.setSuggestQty(item.getSuggestQty());
            itemView.setStockAfterExpected(item.getStockAfterExpected());
            items.add(itemView);
        }
        view.setItems(items);
        return view;
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }
}
