package com.inventory.biz.infra.mapper;

import java.time.LocalDateTime;

public class SuggestionRecord {
    private Long id;
    private String suggestionNo;
    private String runId;
    private String conversationId;
    private String source;
    private String status;
    private Integer salesWindowDays;
    private Integer topN;
    private Integer coverDays;
    private String payloadJson;
    private LocalDateTime createdAt;
    private LocalDateTime confirmedAt;
    private LocalDateTime cancelledAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSuggestionNo() { return suggestionNo; }
    public void setSuggestionNo(String suggestionNo) { this.suggestionNo = suggestionNo; }
    public String getRunId() { return runId; }
    public void setRunId(String runId) { this.runId = runId; }
    public String getConversationId() { return conversationId; }
    public void setConversationId(String conversationId) { this.conversationId = conversationId; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Integer getSalesWindowDays() { return salesWindowDays; }
    public void setSalesWindowDays(Integer salesWindowDays) { this.salesWindowDays = salesWindowDays; }
    public Integer getTopN() { return topN; }
    public void setTopN(Integer topN) { this.topN = topN; }
    public Integer getCoverDays() { return coverDays; }
    public void setCoverDays(Integer coverDays) { this.coverDays = coverDays; }
    public String getPayloadJson() { return payloadJson; }
    public void setPayloadJson(String payloadJson) { this.payloadJson = payloadJson; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getConfirmedAt() { return confirmedAt; }
    public void setConfirmedAt(LocalDateTime confirmedAt) { this.confirmedAt = confirmedAt; }
    public LocalDateTime getCancelledAt() { return cancelledAt; }
    public void setCancelledAt(LocalDateTime cancelledAt) { this.cancelledAt = cancelledAt; }
}
