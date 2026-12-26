package com.inventory.agent.inventory.skill;

import com.fasterxml.jackson.databind.JsonNode;
import com.inventory.agent.infra.mapper.ConversationRecord;
import com.inventory.agent.inventory.InventoryMcpTools;
import com.inventory.agent.inventory.intent.IntentResult;
import com.inventory.agent.inventory.intent.IntentSlots;
import com.inventory.agent.inventory.intent.IntentType;
import org.springframework.stereotype.Component;

@Component
public class QueryLedgerSkill implements InventorySkill {
    private final InventoryMcpTools tools;

    public QueryLedgerSkill(InventoryMcpTools tools) {
        this.tools = tools;
    }

    @Override
    public IntentType type() {
        return IntentType.QUERY_LEDGER;
    }

    @Override
    public SkillResult execute(IntentResult intent, ConversationRecord conversation) {
        IntentSlots slots = intent.getSlots();
        String suggestionNo = slots.getSuggestionNo();
        String skuCode = slots.getSkuCode();
        if ((suggestionNo == null || suggestionNo.isBlank()) && conversation != null) {
            suggestionNo = conversation.getLastSuggestionNo();
        }
        JsonNode data = tools.listLedgers(skuCode, suggestionNo);
        return SkillResult.ok(intent, data, null);
    }
}
