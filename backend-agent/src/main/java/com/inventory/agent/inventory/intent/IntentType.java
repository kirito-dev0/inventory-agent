package com.inventory.agent.inventory.intent;

public enum IntentType {
    CONFIRM_BLOCKED("口头确认或直接改库存"),
    OUT_OF_SCOPE("超出范围"),
    QUERY_HOT_LOW_STOCK("查询高销低库存"),
    LIST_HOT_SKUS("查询高销商品"),
    SEARCH_SKU("查询商品库存"),
    CREATE_SUGGESTION("生成补货建议"),
    GET_SUGGESTION("查看建议单"),
    CANCEL_SUGGESTION("取消建议单"),
    QUERY_LEDGER("查询库存流水"),
    UNKNOWN("无法识别");

    private final String label;

    IntentType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
