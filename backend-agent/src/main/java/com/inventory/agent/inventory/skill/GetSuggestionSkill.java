package com.inventory.agent.inventory.skill;

import com.fasterxml.jackson.databind.JsonNode;
import com.inventory.agent.infra.mapper.ConversationRecord;
import com.inventory.agent.inventory.AgentRunContext;
import com.inventory.agent.inventory.InventoryMcpTools;
import com.inventory.agent.inventory.intent.IntentResult;
import com.inventory.agent.inventory.intent.IntentType;
import org.springframework.stereotype.Component;

@Component
public class GetSuggestionSkill implements InventorySkill {
    private final InventoryMcpTools tools;

    public GetSuggestionSkill(InventoryMcpTools tools) {
        this.tools = tools;
    }

    @Override
    public IntentType type() {
        return IntentType.GET_SUGGESTION;
    }

    @Override
    public SkillResult execute(IntentResult intent, ConversationRecord conversation) {
        String suggestionNo = intent.getSlots().getSuggestionNo();
        if (suggestionNo == null || suggestionNo.isBlank()) {
            return SkillResult.fail(intent, "当前没有可查看的建议单。我可以先帮你生成一张补货建议。");
        }
        JsonNode data = tools.getSuggestion(suggestionNo);
        if ("PENDING_CONFIRM".equals(data.path("status").asText())) {
            AgentRunContext.Holder ctx = AgentRunContext.get();
            ctx.suggestionNo = data.path("suggestionNo").asText();
            ctx.suggestionPayload = data;
        }
        return SkillResult.ok(intent, data, data.path("suggestionNo").asText(suggestionNo));
    }
}
