package com.inventory.agent.inventory;

import com.fasterxml.jackson.databind.JsonNode;

public class AgentRunContext {
    private static final ThreadLocal<Holder> HOLDER = ThreadLocal.withInitial(Holder::new);

    public static void start(String conversationId, String runId) {
        Holder holder = new Holder();
        holder.conversationId = conversationId;
        holder.runId = runId;
        HOLDER.set(holder);
    }

    public static Holder get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }

    public static class Holder {
        public String conversationId;
        public String runId;
        public String suggestionNo;
        public JsonNode suggestionPayload;
        public int seq;
    }
}
