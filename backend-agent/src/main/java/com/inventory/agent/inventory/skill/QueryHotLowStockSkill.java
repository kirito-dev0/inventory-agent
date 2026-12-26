package com.inventory.agent.inventory.skill;

import com.fasterxml.jackson.databind.JsonNode;
import com.inventory.agent.infra.mapper.ConversationRecord;
import com.inventory.agent.inventory.InventoryMcpTools;
import com.inventory.agent.inventory.intent.IntentResult;
import com.inventory.agent.inventory.intent.IntentSlots;
import com.inventory.agent.inventory.intent.IntentType;
import org.springframework.stereotype.Component;

@Component
public class QueryHotLowStockSkill implements InventorySkill {
    private final InventoryMcpTools tools;

    public QueryHotLowStockSkill(InventoryMcpTools tools) {
        this.tools = tools;
    }

    @Override
    public IntentType type() {
        return IntentType.QUERY_HOT_LOW_STOCK;
    }

    @Override
    public SkillResult execute(IntentResult intent, ConversationRecord conversation) {
        IntentSlots slots = intent.getSlots();
        JsonNode data = tools.listHotLowStockSkus(
                slots.salesWindowDaysOrDefault(),
                slots.topNOrDefault(),
                slots.coverDaysOrDefault()
        );
        return SkillResult.ok(intent, data, null);
    }
}
