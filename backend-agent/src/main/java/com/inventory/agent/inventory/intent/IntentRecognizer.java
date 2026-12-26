package com.inventory.agent.inventory.intent;

import com.inventory.agent.infra.mapper.ConversationRecord;
import com.inventory.agent.inventory.ConfirmIntentGuard;
import org.springframework.stereotype.Component;

@Component
public class IntentRecognizer {
    private final ConfirmIntentGuard confirmIntentGuard;
    private final QueryParamExtractor extractor;
    private final IntentClassifier llmClassifier;

    public IntentRecognizer(ConfirmIntentGuard confirmIntentGuard,
                            QueryParamExtractor extractor,
                            IntentClassifier llmClassifier) {
        this.confirmIntentGuard = confirmIntentGuard;
        this.extractor = extractor;
        this.llmClassifier = llmClassifier;
    }

    public IntentResult recognize(String query, ConversationRecord conversation) {
        return recognize(query, conversation, conversation == null ? null : conversation.getLastQuery());
    }

    public IntentResult recognize(String query, ConversationRecord conversation, String previousQuery) {
        IntentSlots slots = extractor.extract(query);
        if (confirmIntentGuard.blocked(query)) {
            return new IntentResult(IntentType.CONFIRM_BLOCKED, slots, "GUARD");
        }
        IntentType ruled = matchRule(query, previousQuery, slots);
        if (ruled != IntentType.UNKNOWN) {
            fillConversationSlots(ruled, slots, conversation);
            return new IntentResult(ruled, slots, "RULE");
        }
        IntentResult llm = llmClassifier.classify(query, conversation, slots, previousQuery);
        if (llm.getType() == IntentType.CONFIRM_BLOCKED) {
            return llm;
        }
        fillConversationSlots(llm.getType(), llm.getSlots(), conversation);
        return llm;
    }

    private IntentType matchRule(String query, String previousQuery, IntentSlots slots) {
        if (query == null || query.isBlank()) {
            return IntentType.UNKNOWN;
        }
        String text = query.replace(" ", "");
        if (containsAny(text, "采购", "改价", "自动巡检", "自动补货计划")) {
            return IntentType.OUT_OF_SCOPE;
        }
        if (containsAny(text, "取消建议", "取消这张", "取消补货", "撤销建议")
                || (text.contains("取消") && text.contains("建议"))) {
            return IntentType.CANCEL_SUGGESTION;
        }
        if (text.contains("流水")) {
            return IntentType.QUERY_LEDGER;
        }
        if (containsAny(text, "补货建议", "出建议", "生成建议", "出补货", "按这个", "就按这个")
                || (text.contains("目标可售") && text.contains("建议"))) {
            return IntentType.CREATE_SUGGESTION;
        }
        if (followUpCreate(text, previousQuery)) {
            return IntentType.CREATE_SUGGESTION;
        }
        if (text.contains("建议单") || slots.getSuggestionNo() != null) {
            return IntentType.GET_SUGGESTION;
        }
        if (slots.getSkuCode() != null && containsAny(text, "查", "搜", "库存", "销量", "看看")) {
            return IntentType.SEARCH_SKU;
        }
        if (containsAny(text, "高销低库存", "库存不太够", "库存不够", "库存不足", "缺货", "可售天数不足", "库存偏低")
                || ((text.contains("卖得好") || text.contains("卖的好")) && containsAny(text, "库存", "不够", "不足", "缺"))) {
            return IntentType.QUERY_HOT_LOW_STOCK;
        }
        if (containsAny(text, "卖得好", "卖的好", "卖得最好", "热销", "高销商品", "高销", "哪些货卖")) {
            return IntentType.LIST_HOT_SKUS;
        }
        if (slots.getSkuCode() != null) {
            return IntentType.SEARCH_SKU;
        }
        return IntentType.UNKNOWN;
    }

    private boolean followUpCreate(String text, String previousQuery) {
        if (previousQuery == null || previousQuery.isBlank()) {
            return false;
        }
        boolean asksCreate = containsAny(text, "继续", "就这些", "按刚才", "按上次");
        String last = previousQuery.replace(" ", "");
        boolean lastWasQuery = containsAny(last, "库存不太够", "库存不够", "缺货", "高销低库存", "卖得好");
        return asksCreate && lastWasQuery;
    }

    private void fillConversationSlots(IntentType type, IntentSlots slots, ConversationRecord conversation) {
        if (conversation == null) {
            return;
        }
        if ((type == IntentType.GET_SUGGESTION || type == IntentType.CANCEL_SUGGESTION)
                && (slots.getSuggestionNo() == null || slots.getSuggestionNo().isBlank())) {
            slots.setSuggestionNo(conversation.getLastSuggestionNo());
        }
        if (type == IntentType.QUERY_LEDGER && (slots.getSkuCode() == null || slots.getSkuCode().isBlank())) {
            slots.setSkuCode(conversation.getLastSkuCode());
        }
    }

    private boolean containsAny(String text, String... keys) {
        for (String key : keys) {
            if (text.contains(key)) {
                return true;
            }
        }
        return false;
    }
}
