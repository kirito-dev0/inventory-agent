package com.inventory.agent.inventory.skill;

import com.fasterxml.jackson.databind.JsonNode;
import com.inventory.agent.infra.mapper.ConversationRecord;
import com.inventory.agent.inventory.InventoryMcpTools;
import com.inventory.agent.inventory.intent.IntentResult;
import com.inventory.agent.inventory.intent.IntentType;
import com.inventory.agent.runtime.AgentException;
import org.springframework.stereotype.Component;

@Component
public class CancelSuggestionSkill implements InventorySkill {
    private final InventoryMcpTools tools;

    public CancelSuggestionSkill(InventoryMcpTools tools) {
        this.tools = tools;
    }

    @Override
    public IntentType type() {
        return IntentType.CANCEL_SUGGESTION;
    }

    @Override
    public SkillResult execute(IntentResult intent, ConversationRecord conversation) {
        String suggestionNo = intent.getSlots().getSuggestionNo();
        if (suggestionNo == null || suggestionNo.isBlank()) {
            return SkillResult.fail(intent, "当前没有可取消的建议单。");
        }
        try {
            JsonNode data = tools.cancelSuggestion(suggestionNo);
            return SkillResult.ok(intent, data, suggestionNo);
        } catch (AgentException ex) {
            return SkillResult.fail(intent, ex.getMessage() == null ? "取消建议单失败" : ex.getMessage());
        }
    }
}
