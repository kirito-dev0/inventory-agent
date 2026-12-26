package com.inventory.agent.inventory.skill;

import com.fasterxml.jackson.databind.JsonNode;
import com.inventory.agent.infra.mapper.ConversationRecord;
import com.inventory.agent.inventory.InventoryMcpTools;
import com.inventory.agent.inventory.intent.IntentResult;
import com.inventory.agent.inventory.intent.IntentSlots;
import com.inventory.agent.inventory.intent.IntentType;
import com.inventory.agent.runtime.AgentException;
import org.springframework.stereotype.Component;

@Component
public class CreateSuggestionSkill implements InventorySkill {
    private final InventoryMcpTools tools;

    public CreateSuggestionSkill(InventoryMcpTools tools) {
        this.tools = tools;
    }

    @Override
    public IntentType type() {
        return IntentType.CREATE_SUGGESTION;
    }

    @Override
    public SkillResult execute(IntentResult intent, ConversationRecord conversation) {
        IntentSlots slots = intent.getSlots();
        try {
            JsonNode data = tools.createReplenishSuggestion(
                    slots.salesWindowDaysOrDefault(),
                    slots.topNOrDefault(),
                    slots.coverDaysOrDefault()
            );
            String suggestionNo = data.path("suggestionNo").asText(null);
            return SkillResult.ok(intent, data, suggestionNo);
        } catch (AgentException ex) {
            if (ex.getMessage() != null && ex.getMessage().contains("SUGGESTION_EMPTY")) {
                return SkillResult.fail(intent, "当前高销商品库存充足，无需补货。");
            }
            throw ex;
        }
    }
}
