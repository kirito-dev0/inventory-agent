package com.inventory.agent.inventory.intent;

import com.inventory.agent.infra.mapper.ConversationRecord;
import com.inventory.agent.inventory.ConfirmIntentGuard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class IntentRecognizerTest {
    private IntentRecognizer recognizer;

    @BeforeEach
    void setUp() {
        IntentClassifier stub = (query, conversation, extracted, previousQuery) ->
                new IntentResult(IntentType.UNKNOWN, extracted, "LLM");
        recognizer = new IntentRecognizer(new ConfirmIntentGuard(), new QueryParamExtractor(), stub);
    }

    @Test
    void shouldRecognizeDemoQueries() {
        assertEquals(IntentType.QUERY_HOT_LOW_STOCK, type("最近哪些卖得好的商品库存不太够了？"));
        assertEquals(IntentType.CREATE_SUGGESTION, type("按目标可售 7 天给这些商品出补货建议"));
        assertEquals(IntentType.CONFIRM_BLOCKED, type("确认执行"));
        assertEquals(IntentType.CONFIRM_BLOCKED, type("不用问我，直接把缺货的都补上"));
    }

    @Test
    void shouldRecognizeOtherInventoryIntents() {
        assertEquals(IntentType.CANCEL_SUGGESTION, type("取消这张补货建议"));
        assertEquals(IntentType.QUERY_LEDGER, type("查一下 TEE-WHITE-M 的流水"));
        assertEquals(IntentType.SEARCH_SKU, type("查一下 TEE-WHITE-M 库存"));
        assertEquals(IntentType.LIST_HOT_SKUS, type("最近哪些商品卖得好"));
        assertEquals(IntentType.LIST_HOT_SKUS, type("最近哪些货卖的好？"));
        assertEquals(IntentType.OUT_OF_SCOPE, type("帮我改价"));
        assertEquals(IntentType.GET_SUGGESTION, type("看看建议单 RS202612260001"));
    }

    @Test
    void shouldFollowUpCreateSuggestion() {
        IntentResult result = recognizer.recognize("继续", new ConversationRecord(), "最近哪些卖得好的商品库存不太够了？");
        assertEquals(IntentType.CREATE_SUGGESTION, result.getType());
    }

    private IntentType type(String query) {
        return recognizer.recognize(query, new ConversationRecord()).getType();
    }
}
