package com.inventory.agent.inventory.skill;

import com.fasterxml.jackson.databind.JsonNode;
import com.inventory.agent.inventory.intent.IntentResult;

public class SkillResult {
    private final IntentResult intent;
    private final boolean success;
    private final String errorMessage;
    private final JsonNode data;
    private final String suggestionNo;

    private SkillResult(IntentResult intent, boolean success, String errorMessage, JsonNode data, String suggestionNo) {
        this.intent = intent;
        this.success = success;
        this.errorMessage = errorMessage;
        this.data = data;
        this.suggestionNo = suggestionNo;
    }

    public static SkillResult ok(IntentResult intent, JsonNode data, String suggestionNo) {
        return new SkillResult(intent, true, null, data, suggestionNo);
    }

    public static SkillResult fail(IntentResult intent, String errorMessage) {
        return new SkillResult(intent, false, errorMessage, null, null);
    }

    public IntentResult getIntent() { return intent; }
    public boolean isSuccess() { return success; }
    public String getErrorMessage() { return errorMessage; }
    public JsonNode getData() { return data; }
    public String getSuggestionNo() { return suggestionNo; }
}
