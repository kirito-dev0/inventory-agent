package com.inventory.agent.inventory;

import com.fasterxml.jackson.databind.JsonNode;
import com.inventory.agent.mcp.BizMcpClient;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
public class InventoryMcpTools {
    private final BizMcpClient mcpClient;

    public InventoryMcpTools(BizMcpClient mcpClient) {
        this.mcpClient = mcpClient;
    }

    public JsonNode searchSkus(String keyword) {
        return mcpClient.callTool("searchSkus", Map.of("keyword", keyword == null ? "" : keyword));
    }

    public JsonNode listHotSkus(Integer salesWindowDays, Integer topN) {
        Map<String, Object> args = new HashMap<>();
        args.put("salesWindowDays", salesWindowDays);
        args.put("topN", topN);
        return mcpClient.callTool("listHotSkus", args);
    }

    public JsonNode listHotLowStockSkus(Integer salesWindowDays, Integer topN, Integer coverDays) {
        Map<String, Object> args = new HashMap<>();
        args.put("salesWindowDays", salesWindowDays);
        args.put("topN", topN);
        args.put("coverDays", coverDays);
        return mcpClient.callTool("listHotLowStockSkus", args);
    }

    public JsonNode createReplenishSuggestion(Integer salesWindowDays, Integer topN, Integer coverDays) {
        AgentRunContext.Holder ctx = AgentRunContext.get();
        Map<String, Object> args = new HashMap<>();
        args.put("salesWindowDays", salesWindowDays);
        args.put("topN", topN);
        args.put("coverDays", coverDays);
        args.put("conversationId", ctx.conversationId);
        args.put("runId", ctx.runId);
        JsonNode result = mcpClient.callTool("createReplenishSuggestion", args);
        if (result.has("suggestionNo")) {
            ctx.suggestionNo = result.path("suggestionNo").asText();
            ctx.suggestionPayload = result;
        }
        return result;
    }

    public JsonNode getSuggestion(String suggestionNo) {
        return mcpClient.callTool("getSuggestion", Map.of("suggestionNo", suggestionNo));
    }

    public JsonNode cancelSuggestion(String suggestionNo) {
        return mcpClient.callTool("cancelSuggestion", Map.of("suggestionNo", suggestionNo));
    }

    public JsonNode listLedgers(String skuCode, String suggestionNo) {
        Map<String, Object> args = new HashMap<>();
        args.put("skuCode", skuCode);
        args.put("suggestionNo", suggestionNo);
        return mcpClient.callTool("listLedgers", args);
    }
}
