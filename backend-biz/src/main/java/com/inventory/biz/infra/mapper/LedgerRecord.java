package com.inventory.biz.infra.mapper;

import java.time.LocalDateTime;

public class LedgerRecord {
    private Long id;
    private String ledgerNo;
    private Long skuId;
    private String skuCode;
    private String changeType;
    private Integer qtyBefore;
    private Integer qtyDelta;
    private Integer qtyAfter;
    private String suggestionNo;
    private String stepId;
    private String source;
    private LocalDateTime createdAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLedgerNo() { return ledgerNo; }
    public void setLedgerNo(String ledgerNo) { this.ledgerNo = ledgerNo; }
    public Long getSkuId() { return skuId; }
    public void setSkuId(Long skuId) { this.skuId = skuId; }
    public String getSkuCode() { return skuCode; }
    public void setSkuCode(String skuCode) { this.skuCode = skuCode; }
    public String getChangeType() { return changeType; }
    public void setChangeType(String changeType) { this.changeType = changeType; }
    public Integer getQtyBefore() { return qtyBefore; }
    public void setQtyBefore(Integer qtyBefore) { this.qtyBefore = qtyBefore; }
    public Integer getQtyDelta() { return qtyDelta; }
    public void setQtyDelta(Integer qtyDelta) { this.qtyDelta = qtyDelta; }
    public Integer getQtyAfter() { return qtyAfter; }
    public void setQtyAfter(Integer qtyAfter) { this.qtyAfter = qtyAfter; }
    public String getSuggestionNo() { return suggestionNo; }
    public void setSuggestionNo(String suggestionNo) { this.suggestionNo = suggestionNo; }
    public String getStepId() { return stepId; }
    public void setStepId(String stepId) { this.stepId = stepId; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
