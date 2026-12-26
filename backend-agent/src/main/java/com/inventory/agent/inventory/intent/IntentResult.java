package com.inventory.agent.inventory.intent;

public class IntentResult {
    private final IntentType type;
    private final IntentSlots slots;
    private final String source;

    public IntentResult(IntentType type, IntentSlots slots, String source) {
        this.type = type;
        this.slots = slots == null ? new IntentSlots() : slots;
        this.source = source;
    }

    public IntentType getType() { return type; }
    public IntentSlots getSlots() { return slots; }
    public String getSource() { return source; }
}
