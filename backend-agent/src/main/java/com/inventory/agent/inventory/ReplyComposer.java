package com.inventory.agent.inventory;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.agent.inventory.intent.IntentResult;
import com.inventory.agent.inventory.intent.IntentSlots;
import com.inventory.agent.inventory.intent.IntentType;
import com.inventory.agent.inventory.skill.SkillResult;
import com.inventory.agent.runtime.RunTraceService;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class ReplyComposer {
    private final LlmClient llmClient;
    private final InventoryPromptFactory promptFactory;
    private final ObjectMapper objectMapper;
    private final RunTraceService runTraceService;

    public ReplyComposer(LlmClient llmClient, InventoryPromptFactory promptFactory, ObjectMapper objectMapper, RunTraceService runTraceService) {
        this.llmClient = llmClient;
        this.promptFactory = promptFactory;
        this.objectMapper = objectMapper;
        this.runTraceService = runTraceService;
    }

    public String compose(String query, IntentResult intent, SkillResult skillResult) {
        String template = template(intent, skillResult);
        String system = promptFactory.explainPrompt();
        String user = explainInput(query, intent, skillResult, template);
        if (llmClient == null || !llmClient.available()) {
            recordExplain("未配置模型，使用模板回复", system, user, template, null, null, true);
            return template;
        }
        try {
            String explained = llmClient.complete(system, user);
            if (explained == null || explained.isBlank()) {
                recordExplain("模型返回空，回退模板回复", system, user, template, explained, null, true);
                return template;
            }
            String reply = sanitize(explained.trim(), needsConfirmHint(intent, skillResult));
            recordExplain("大模型解释技能结果", system, user, reply, explained, null, false);
            return reply;
        } catch (Exception ex) {
            recordExplain("模型解释失败，回退模板回复", system, user, template, null, ex.getMessage(), true);
            return template;
        }
    }

    private void recordExplain(String title, String system, String user, String reply, String raw, String error, boolean usedTemplate) {
        if (runTraceService == null) {
            return;
        }
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("system", system);
        detail.put("user", user);
        detail.put("raw", raw);
        detail.put("reply", reply);
        detail.put("error", error);
        detail.put("usedTemplate", usedTemplate);
        runTraceService.record("LLM_EXPLAIN", title, detail);
    }

    public String template(IntentResult intent, SkillResult skillResult) {
        if (intent.getType() == IntentType.OUT_OF_SCOPE) {
            return "这件事超出库存助手范围。我可以帮你查高销低库存、生成补货建议、取消建议单或查流水。";
        }
        if (intent.getType() == IntentType.UNKNOWN) {
            return "我可以帮你查高销低库存、生成补货建议、取消建议单或查流水。请再说具体一点，例如「最近哪些卖得好的商品库存不太够了？」";
        }
        if (skillResult == null) {
            return "这次没有执行到库存操作。";
        }
        if (!skillResult.isSuccess()) {
            return skillResult.getErrorMessage();
        }
        return switch (intent.getType()) {
            case QUERY_HOT_LOW_STOCK -> skuList("当前高销低库存商品如下", intent.getSlots(), skillResult.getData(), true);
            case LIST_HOT_SKUS -> skuList("当前高销商品如下", intent.getSlots(), skillResult.getData(), false);
            case SEARCH_SKU -> skuList("查询到的商品如下", intent.getSlots(), skillResult.getData(), false);
            case CREATE_SUGGESTION -> suggestionReply(skillResult.getData(), true);
            case GET_SUGGESTION -> suggestionReply(skillResult.getData(), false);
            case CANCEL_SUGGESTION -> "建议单 " + text(skillResult.getData(), "suggestionNo") + " 已取消，库存没有变化。";
            case QUERY_LEDGER -> ledgerReply(skillResult.getData());
            default -> "已完成处理。";
        };
    }

    private String explainInput(String query, IntentResult intent, SkillResult skillResult, String template) {
        String data = "";
        if (skillResult != null && skillResult.getData() != null) {
            data = write(skillResult.getData());
        } else if (skillResult != null && skillResult.getErrorMessage() != null) {
            data = skillResult.getErrorMessage();
        }
        return """
                用户问题：%s
                识别意图：%s
                技能是否成功：%s
                技能结果 JSON：%s
                本轮是否需要提示确认按钮：%s
                如果不需要，回复里不要出现确认按钮、确认补货、确认前不会加库存。
                如果不确定怎么组织语言，可以参考这份模板回复，但数字必须和 JSON 一致：
                %s
                """.formatted(
                query,
                intent.getType().getLabel(),
                skillResult == null || skillResult.isSuccess(),
                data,
                needsConfirmHint(intent, skillResult) ? "是" : "否",
                template
        );
    }

    boolean needsConfirmHint(IntentResult intent, SkillResult skillResult) {
        if (intent == null || skillResult == null || !skillResult.isSuccess() || skillResult.getData() == null) {
            return false;
        }
        if (intent.getType() == IntentType.CREATE_SUGGESTION) {
            return true;
        }
        return intent.getType() == IntentType.GET_SUGGESTION
                && "PENDING_CONFIRM".equals(skillResult.getData().path("status").asText());
    }

    String sanitize(String reply, boolean needsConfirmHint) {
        if (needsConfirmHint || reply == null || reply.isBlank()) {
            return reply;
        }
        StringBuilder builder = new StringBuilder();
        for (String line : reply.split("\\R")) {
            String text = line.trim();
            if (text.contains("确认按钮") || text.contains("确认补货") || text.contains("确认前不会")) {
                continue;
            }
            if (builder.length() > 0) {
                builder.append('\n');
            }
            builder.append(line);
        }
        return builder.toString().trim();
    }

    private String skuList(String title, IntentSlots slots, JsonNode data, boolean lowStock) {
        StringBuilder builder = new StringBuilder();
        builder.append(title)
                .append("（近 ").append(slots.salesWindowDaysOrDefault()).append(" 日");
        if (lowStock) {
            builder.append("，目标可售 ").append(slots.coverDaysOrDefault()).append(" 天");
        }
        builder.append("）：\n");
        if (data == null || !data.isArray() || data.isEmpty()) {
            builder.append(lowStock ? "当前没有高销低库存商品。" : "没有查到商品。");
            return builder.toString();
        }
        for (JsonNode item : data) {
            builder.append("- **").append(text(item, "skuCode")).append("**");
            if (item.hasNonNull("spuName")) {
                builder.append(" ").append(item.path("spuName").asText());
            }
            builder.append("：销量 ").append(text(item, "windowSales"))
                    .append("，库存 ").append(text(item, "sellableQty"))
                    .append("，可售天数 ").append(text(item, "coverDays"))
                    .append('\n');
        }
        if (lowStock) {
            builder.append("需要的话，我可以按同样规则生成补货建议。");
        }
        return builder.toString().trim();
    }

    private String suggestionReply(JsonNode data, boolean created) {
        if (data == null || data.isMissingNode()) {
            return "没有拿到建议单结果。";
        }
        StringBuilder builder = new StringBuilder();
        String suggestionNo = text(data, "suggestionNo");
        String status = text(data, "status");
        if (created) {
            builder.append("已生成建议单 **").append(suggestionNo).append("**，状态待确认。确认前不会增加库存。\n");
        } else {
            builder.append("建议单 **").append(suggestionNo).append("** 当前状态：").append(statusLabel(status)).append("。\n");
        }
        builder.append("按近 ").append(text(data, "salesWindowDays"))
                .append(" 日、目标可售 ").append(text(data, "coverDays")).append(" 天：\n");
        JsonNode items = data.path("items");
        if (items.isArray()) {
            for (JsonNode item : items) {
                builder.append("- **").append(text(item, "skuCode")).append("**：库存 ")
                        .append(text(item, "stockBefore"))
                        .append("，可售天数 ").append(text(item, "coverDaysBefore"))
                        .append("，建议补货 ").append(text(item, "suggestQty"))
                        .append('\n');
            }
        }
        if ("PENDING_CONFIRM".equals(status) || created) {
            builder.append("请点击确认补货按钮，确认前不会加库存。");
        }
        return builder.toString().trim();
    }

    private String ledgerReply(JsonNode data) {
        if (data == null || !data.isArray() || data.isEmpty()) {
            return "没有查到库存流水。";
        }
        StringBuilder builder = new StringBuilder("最近库存流水：\n");
        int count = 0;
        for (JsonNode item : data) {
            if (count++ >= 8) {
                builder.append("其余流水可在库存流水页查看。");
                break;
            }
            builder.append("- ").append(text(item, "skuCode"))
                    .append("：").append(text(item, "qtyBefore"))
                    .append(" → ").append(text(item, "qtyAfter"))
                    .append("（").append(text(item, "qtyDelta")).append("）");
            if (item.hasNonNull("suggestionNo") && !item.path("suggestionNo").asText().isBlank()) {
                builder.append("，建议单 ").append(item.path("suggestionNo").asText());
            }
            builder.append('\n');
        }
        return builder.toString().trim();
    }

    private String statusLabel(String status) {
        return switch (status) {
            case "PENDING_CONFIRM" -> "待确认";
            case "EXECUTED" -> "已执行";
            case "CANCELLED" -> "已取消";
            default -> status;
        };
    }

    private String text(JsonNode node, String field) {
        if (node == null || node.isMissingNode() || node.path(field).isMissingNode() || node.path(field).isNull()) {
            return "-";
        }
        return node.path(field).asText();
    }

    private String write(JsonNode node) {
        try {
            return objectMapper.writeValueAsString(node);
        } catch (Exception ex) {
            return String.valueOf(node);
        }
    }
}
