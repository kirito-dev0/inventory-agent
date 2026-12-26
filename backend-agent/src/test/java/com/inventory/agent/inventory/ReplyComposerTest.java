package com.inventory.agent.inventory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.agent.inventory.intent.IntentResult;
import com.inventory.agent.inventory.intent.IntentSlots;
import com.inventory.agent.inventory.intent.IntentType;
import com.inventory.agent.inventory.skill.SkillResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReplyComposerTest {
    private final ReplyComposer composer = new ReplyComposer(null, new InventoryPromptFactory(), new ObjectMapper(), null);

    @Test
    void shouldDropConfirmHintWhenOnlyListingHotSkus() {
        IntentResult intent = new IntentResult(IntentType.LIST_HOT_SKUS, new IntentSlots(), "RULE");
        SkillResult result = SkillResult.ok(intent, new ObjectMapper().createArrayNode(), null);
        String reply = composer.sanitize("当前高销商品如下\n请点击确认按钮，确认前不会加库存。", composer.needsConfirmHint(intent, result));
        assertFalse(composer.needsConfirmHint(intent, result));
        assertFalse(reply.contains("确认按钮"));
        assertTrue(reply.contains("当前高销商品如下"));
    }
}
