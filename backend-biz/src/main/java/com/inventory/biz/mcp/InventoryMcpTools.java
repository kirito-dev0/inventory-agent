package com.inventory.biz.mcp;

import com.inventory.biz.domain.QueryParams;
import com.inventory.biz.domain.catalog.HotLowStockQueryService;
import com.inventory.biz.domain.ledger.InventoryLedgerService;
import com.inventory.biz.domain.replenish.SuggestionAppService;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class InventoryMcpTools {
    private final HotLowStockQueryService queryService;
    private final SuggestionAppService suggestionAppService;
    private final InventoryLedgerService ledgerService;

    public InventoryMcpTools(HotLowStockQueryService queryService,
                             SuggestionAppService suggestionAppService,
                             InventoryLedgerService ledgerService) {
        this.queryService = queryService;
        this.suggestionAppService = suggestionAppService;
        this.ledgerService = ledgerService;
    }

    public List<Map<String, Object>> listTools() {
        return List.of(
                tool("searchSkus", "按关键词查询 SKU 销量与库存", Map.of("keyword", "string")),
                tool("listHotSkus", "查询高销 SKU", Map.of("salesWindowDays", "integer", "topN", "integer")),
                tool("listHotLowStockSkus", "查询高销且可售天数不足的 SKU", Map.of("salesWindowDays", "integer", "topN", "integer", "coverDays", "integer")),
                tool("createReplenishSuggestion", "按规则创建待确认补货建议单", Map.of("salesWindowDays", "integer", "topN", "integer", "coverDays", "integer", "conversationId", "string", "runId", "string")),
                tool("getSuggestion", "查询建议单", Map.of("suggestionNo", "string")),
                tool("cancelSuggestion", "取消待确认建议单", Map.of("suggestionNo", "string")),
                tool("listLedgers", "查询库存流水", Map.of("skuCode", "string", "suggestionNo", "string"))
        );
    }

    public Object call(String name, Map<String, Object> args) {
        Map<String, Object> safe = args == null ? Map.of() : args;
        return switch (name) {
            case "searchSkus" -> queryService.listSkus(str(safe.get("keyword")), false);
            case "listHotSkus" -> queryService.listHotSkus(QueryParams.of(intVal(safe.get("salesWindowDays")), intVal(safe.get("topN")), 7));
            case "listHotLowStockSkus" -> queryService.listHotLowStock(QueryParams.of(intVal(safe.get("salesWindowDays")), intVal(safe.get("topN")), intVal(safe.get("coverDays"))));
            case "createReplenishSuggestion" -> suggestionAppService.create(
                    QueryParams.of(intVal(safe.get("salesWindowDays")), intVal(safe.get("topN")), intVal(safe.get("coverDays"))),
                    "CHAT", str(safe.get("conversationId")), str(safe.get("runId")));
            case "getSuggestion" -> suggestionAppService.get(str(safe.get("suggestionNo")));
            case "cancelSuggestion" -> suggestionAppService.cancel(str(safe.get("suggestionNo")));
            case "listLedgers" -> ledgerService.list(str(safe.get("skuCode")), str(safe.get("suggestionNo")));
            default -> throw new IllegalArgumentException("未知工具: " + name);
        };
    }

    private Map<String, Object> tool(String name, String description, Map<String, String> props) {
        Map<String, Object> properties = new LinkedHashMap<>();
        props.forEach((key, type) -> properties.put(key, Map.of("type", type)));
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        schema.put("properties", properties);
        Map<String, Object> tool = new LinkedHashMap<>();
        tool.put("name", name);
        tool.put("description", description);
        tool.put("inputSchema", schema);
        return tool;
    }

    private String str(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private Integer intVal(Object value) {
        if (value == null || String.valueOf(value).isBlank() || "null".equals(String.valueOf(value))) {
            return null;
        }
        return Integer.valueOf(String.valueOf(value));
    }
}
