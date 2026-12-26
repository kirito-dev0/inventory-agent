package com.inventory.agent.inventory.skill;

import com.fasterxml.jackson.databind.JsonNode;
import com.inventory.agent.infra.mapper.ConversationRecord;
import com.inventory.agent.inventory.InventoryMcpTools;
import com.inventory.agent.inventory.intent.IntentResult;
import com.inventory.agent.inventory.intent.IntentSlots;
import com.inventory.agent.inventory.intent.IntentType;
import org.springframework.stereotype.Component;

@Component
public class SearchSkuSkill implements InventorySkill {
    private final InventoryMcpTools tools;

    public SearchSkuSkill(InventoryMcpTools tools) {
        this.tools = tools;
    }

    @Override
    public IntentType type() {
        return IntentType.SEARCH_SKU;
    }

    @Override
    public SkillResult execute(IntentResult intent, ConversationRecord conversation) {
        IntentSlots slots = intent.getSlots();
        String keyword = firstNonBlank(slots.getSkuCode(), slots.getKeyword());
        JsonNode data = tools.searchSkus(keyword);
        if (conversation != null && keyword != null) {
            conversation.setLastSkuCode(keyword);
        }
        return SkillResult.ok(intent, data, null);
    }

    private String firstNonBlank(String first, String second) {
        if (first != null && !first.isBlank()) {
            return first;
        }
        return second;
    }
}
