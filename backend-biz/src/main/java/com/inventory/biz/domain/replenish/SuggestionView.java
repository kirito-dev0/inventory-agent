package com.inventory.biz.domain.replenish;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SuggestionView {
    private String suggestionNo;
    private String status;
    private String source;
    private Integer salesWindowDays;
    private Integer topN;
    private Integer coverDays;
    private String conversationId;
    private String runId;
    private LocalDateTime createdAt;
    private List<SuggestionItemView> items = new ArrayList<>();

    public String getSuggestionNo() { return suggestionNo; }
    public void setSuggestionNo(String suggestionNo) { this.suggestionNo = suggestionNo; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public Integer getSalesWindowDays() { return salesWindowDays; }
    public void setSalesWindowDays(Integer salesWindowDays) { this.salesWindowDays = salesWindowDays; }
    public Integer getTopN() { return topN; }
    public void setTopN(Integer topN) { this.topN = topN; }
    public Integer getCoverDays() { return coverDays; }
    public void setCoverDays(Integer coverDays) { this.coverDays = coverDays; }
    public String getConversationId() { return conversationId; }
    public void setConversationId(String conversationId) { this.conversationId = conversationId; }
    public String getRunId() { return runId; }
    public void setRunId(String runId) { this.runId = runId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<SuggestionItemView> getItems() { return items; }
    public void setItems(List<SuggestionItemView> items) { this.items = items; }
}
