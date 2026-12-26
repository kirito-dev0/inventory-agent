package com.inventory.agent.runtime;

public final class RedisKeys {
    private RedisKeys() {}

    public static String events(String conversationId) {
        return "stock_agent:v1:" + conversationId + ":events";
    }

    public static String runtime(String conversationId) {
        return "stock_agent:v1:" + conversationId + ":runtime";
    }
}
