package com.inventory.agent.inventory.intent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.agent.infra.mapper.ConversationRecord;
import com.inventory.agent.inventory.LlmClient;
import com.inventory.agent.runtime.RunTraceService;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class LlmIntentClassifier implements IntentClassifier {
    private final LlmClient llmClient;
    private final ObjectMapper objectMapper;
    private final RunTraceService runTraceService;

    public LlmIntentClassifier(LlmClient llmClient, ObjectMapper objectMapper, RunTraceService runTraceService) {
        this.llmClient = llmClient;
        this.objectMapper = objectMapper;
        this.runTraceService = runTraceService;
    }

    @Override
    public IntentResult classify(String query, ConversationRecord conversation, IntentSlots extracted, String previousQuery) {
        String system = systemPrompt();
        String user = userPrompt(query, conversation, previousQuery);
        if (!llmClient.available()) {
            record("规则未命中，且未配置模型", system, user, null, "LLM_UNAVAILABLE", IntentType.UNKNOWN);
            return new IntentResult(IntentType.UNKNOWN, extracted, "LLM");
        }
        try {
            String raw = llmClient.complete(system, user);
            JsonNode node = objectMapper.readTree(unwrap(raw));
            IntentType type = parseType(node.path("intent").asText());
            IntentSlots slots = new IntentSlots();
            slots.mergeFrom(extracted);
            slots.mergeFrom(readSlots(node));
            record("大模型意图分类", system, user, raw, null, type);
            return new IntentResult(type, slots, "LLM");
        } catch (Exception ex) {
            record("大模型意图分类失败", system, user, null, ex.getMessage(), IntentType.UNKNOWN);
            return new IntentResult(IntentType.UNKNOWN, extracted, "LLM");
        }
    }

    private void record(String title, String system, String user, String raw, String error, IntentType type) {
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("system", system);
        detail.put("user", user);
        detail.put("raw", raw);
        detail.put("error", error);
        detail.put("parsedIntent", type == null ? null : type.name());
        runTraceService.record("LLM_INTENT", title, detail);
    }

    private String systemPrompt() {
        return """
                你是库存运营助手的意图分类器。只输出 JSON，不要解释，不要 Markdown。
                intent 只能是以下之一：
                QUERY_HOT_LOW_STOCK, LIST_HOT_SKUS, SEARCH_SKU, CREATE_SUGGESTION, GET_SUGGESTION, CANCEL_SUGGESTION, QUERY_LEDGER, OUT_OF_SCOPE, CONFIRM_BLOCKED, UNKNOWN
                同时输出 salesWindowDays、topN、coverDays、keyword、skuCode、suggestionNo，没有则填 null。
                用户口头要求确认补货、直接改库存时，intent 必须是 CONFIRM_BLOCKED。
                采购、改价、自动巡检属于 OUT_OF_SCOPE。
                """;
    }

    private String userPrompt(String query, ConversationRecord conversation, String previousQuery) {
        String lastSuggestionNo = conversation == null ? "" : nullToEmpty(conversation.getLastSuggestionNo());
        return "用户问题：" + query + "\n上次问题：" + nullToEmpty(previousQuery) + "\n上次建议单：" + lastSuggestionNo
                + "\n说明：如果用户说继续、就按这个，且上次是在查缺货，应识别为 CREATE_SUGGESTION。";
    }

    private IntentSlots readSlots(JsonNode node) {
        IntentSlots slots = new IntentSlots();
        slots.setSalesWindowDays(intOrNull(node.get("salesWindowDays")));
        slots.setTopN(intOrNull(node.get("topN")));
        slots.setCoverDays(intOrNull(node.get("coverDays")));
        slots.setKeyword(textOrNull(node.get("keyword")));
        slots.setSkuCode(textOrNull(node.get("skuCode")));
        slots.setSuggestionNo(textOrNull(node.get("suggestionNo")));
        return slots;
    }

    private IntentType parseType(String raw) {
        if (raw == null || raw.isBlank()) {
            return IntentType.UNKNOWN;
        }
        try {
            return IntentType.valueOf(raw.trim());
        } catch (IllegalArgumentException ex) {
            return IntentType.UNKNOWN;
        }
    }

    private String unwrap(String raw) {
        if (raw == null) {
            return "{}";
        }
        String text = raw.trim();
        if (text.startsWith("```")) {
            text = text.replaceFirst("^```(?:json)?", "").replaceFirst("```$", "").trim();
        }
        int start = text.indexOf('{');
        int end = text.lastIndexOf('}');
        if (start >= 0 && end > start) {
            return text.substring(start, end + 1);
        }
        return text;
    }

    private Integer intOrNull(JsonNode node) {
        if (node == null || node.isNull() || node.isMissingNode() || node.asText().isBlank() || "null".equalsIgnoreCase(node.asText())) {
            return null;
        }
        return node.asInt();
    }

    private String textOrNull(JsonNode node) {
        if (node == null || node.isNull() || node.isMissingNode()) {
            return null;
        }
        String text = node.asText();
        return text == null || text.isBlank() || "null".equalsIgnoreCase(text) ? null : text;
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
