package com.inventory.agent.inventory.intent;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class QueryParamExtractorTest {
    private final QueryParamExtractor extractor = new QueryParamExtractor();

    @Test
    void shouldExtractWindowCoverAndSku() {
        IntentSlots slots = extractor.extract("按近 30 日、目标可售 10 天，查 TEE-WHITE-M，Top 5，建议单 RS202612260001");
        assertEquals(30, slots.getSalesWindowDays());
        assertEquals(10, slots.getCoverDays());
        assertEquals(5, slots.getTopN());
        assertEquals("TEE-WHITE-M", slots.getSkuCode());
        assertEquals("RS202612260001", slots.getSuggestionNo());
    }

    @Test
    void shouldKeepDefaultsWhenUnspecified() {
        IntentSlots slots = extractor.extract("最近哪些卖得好的商品库存不太够了？");
        assertNull(slots.getSalesWindowDays());
        assertEquals(7, slots.salesWindowDaysOrDefault());
        assertEquals(7, slots.coverDaysOrDefault());
        assertEquals(10, slots.topNOrDefault());
    }
}
