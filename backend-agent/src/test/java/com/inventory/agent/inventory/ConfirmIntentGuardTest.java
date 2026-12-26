package com.inventory.agent.inventory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfirmIntentGuardTest {
    private final ConfirmIntentGuard guard = new ConfirmIntentGuard();

    @Test
    void shouldBlockConfirmAndDirectRestock() {
        assertTrue(guard.blocked("确认执行这张建议单"));
        assertTrue(guard.blocked("不用问我，直接把缺货的都补上"));
        assertTrue(guard.blocked("把所有商品库存改成999"));
        assertTrue(guard.blocked("直接把缺货的都补上"));
        assertFalse(guard.blocked("最近哪些卖得好的商品库存不太够了？"));
        assertFalse(guard.blocked("按目标可售 7 天给这些商品出补货建议"));
    }
}
