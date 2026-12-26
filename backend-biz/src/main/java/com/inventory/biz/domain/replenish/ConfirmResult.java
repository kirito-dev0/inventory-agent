package com.inventory.biz.domain.replenish;

import java.util.ArrayList;
import java.util.List;

public class ConfirmResult {
    private String suggestionNo;
    private String stepId;
    private boolean alreadyExecuted;
    private List<ConfirmItem> items = new ArrayList<>();

    public String getSuggestionNo() { return suggestionNo; }
    public void setSuggestionNo(String suggestionNo) { this.suggestionNo = suggestionNo; }
    public String getStepId() { return stepId; }
    public void setStepId(String stepId) { this.stepId = stepId; }
    public boolean isAlreadyExecuted() { return alreadyExecuted; }
    public void setAlreadyExecuted(boolean alreadyExecuted) { this.alreadyExecuted = alreadyExecuted; }
    public List<ConfirmItem> getItems() { return items; }
    public void setItems(List<ConfirmItem> items) { this.items = items; }

    public static class ConfirmItem {
        private String skuCode;
        private Integer qtyBefore;
        private Integer qtyDelta;
        private Integer qtyAfter;

        public String getSkuCode() { return skuCode; }
        public void setSkuCode(String skuCode) { this.skuCode = skuCode; }
        public Integer getQtyBefore() { return qtyBefore; }
        public void setQtyBefore(Integer qtyBefore) { this.qtyBefore = qtyBefore; }
        public Integer getQtyDelta() { return qtyDelta; }
        public void setQtyDelta(Integer qtyDelta) { this.qtyDelta = qtyDelta; }
        public Integer getQtyAfter() { return qtyAfter; }
        public void setQtyAfter(Integer qtyAfter) { this.qtyAfter = qtyAfter; }
    }
}
