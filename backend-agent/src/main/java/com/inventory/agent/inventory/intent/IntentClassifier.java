package com.inventory.agent.inventory.intent;

import com.inventory.agent.infra.mapper.ConversationRecord;

public interface IntentClassifier {
    IntentResult classify(String query, ConversationRecord conversation, IntentSlots extracted, String previousQuery);
}
