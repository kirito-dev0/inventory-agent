package com.inventory.agent.infra.mapper;

import java.time.LocalDateTime;

public class ConversationRecord {
    private String conversationId;
    private String shopId;
    private String uid;
    private String lastQuery;
    private String lastRunId;
    private String lastSkuCode;
    private String lastSuggestionNo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public String getConversationId() { return conversationId; }
    public void setConversationId(String conversationId) { this.conversationId = conversationId; }
    public String getShopId() { return shopId; }
    public void setShopId(String shopId) { this.shopId = shopId; }
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getLastQuery() { return lastQuery; }
    public void setLastQuery(String lastQuery) { this.lastQuery = lastQuery; }
    public String getLastRunId() { return lastRunId; }
    public void setLastRunId(String lastRunId) { this.lastRunId = lastRunId; }
    public String getLastSkuCode() { return lastSkuCode; }
    public void setLastSkuCode(String lastSkuCode) { this.lastSkuCode = lastSkuCode; }
    public String getLastSuggestionNo() { return lastSuggestionNo; }
    public void setLastSuggestionNo(String lastSuggestionNo) { this.lastSuggestionNo = lastSuggestionNo; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
