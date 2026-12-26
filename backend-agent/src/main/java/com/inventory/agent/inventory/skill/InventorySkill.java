package com.inventory.agent.inventory.skill;

import com.inventory.agent.infra.mapper.ConversationRecord;
import com.inventory.agent.inventory.intent.IntentResult;
import com.inventory.agent.inventory.intent.IntentType;

public interface InventorySkill {
    IntentType type();

    SkillResult execute(IntentResult intent, ConversationRecord conversation);
}
