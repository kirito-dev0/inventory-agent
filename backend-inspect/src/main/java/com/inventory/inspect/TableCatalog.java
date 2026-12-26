package com.inventory.inspect;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TableCatalog {
    private TableCatalog() {
    }

    public static final List<TableMeta> TABLES = List.of(
            new TableMeta("spu", "业务", "商品"),
            new TableMeta("sku", "业务", "规格"),
            new TableMeta("sku_stock", "业务", "可售库存"),
            new TableMeta("sku_sales_daily", "业务", "日销量"),
            new TableMeta("replenish_suggestion", "业务", "建议单"),
            new TableMeta("replenish_suggestion_item", "业务", "建议单明细"),
            new TableMeta("operation_step", "业务", "确认执行步骤"),
            new TableMeta("inventory_ledger", "业务", "库存流水"),
            new TableMeta("conversation", "Agent", "会话"),
            new TableMeta("run_record", "Agent", "一轮对话"),
            new TableMeta("chat_message", "Agent", "聊天消息"),
            new TableMeta("run_step", "Agent", "对话步骤对照")
    );

    public static TableMeta require(String name) {
        return TABLES.stream()
                .filter(item -> item.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("不支持的表：" + name));
    }

    public static Map<String, TableMeta> asMap() {
        Map<String, TableMeta> map = new LinkedHashMap<>();
        for (TableMeta table : TABLES) {
            map.put(table.name(), table);
        }
        return map;
    }

    public record TableMeta(String name, String group, String label) {
    }
}
