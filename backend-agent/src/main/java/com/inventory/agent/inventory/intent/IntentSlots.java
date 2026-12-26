package com.inventory.agent.inventory.intent;

public class IntentSlots {
    private Integer salesWindowDays;
    private Integer topN;
    private Integer coverDays;
    private String keyword;
    private String skuCode;
    private String suggestionNo;

    public int salesWindowDaysOrDefault() {
        return salesWindowDays == null ? 7 : salesWindowDays;
    }

    public int topNOrDefault() {
        return topN == null ? 10 : topN;
    }

    public int coverDaysOrDefault() {
        return coverDays == null ? 7 : coverDays;
    }

    public Integer getSalesWindowDays() { return salesWindowDays; }
    public void setSalesWindowDays(Integer salesWindowDays) { this.salesWindowDays = salesWindowDays; }
    public Integer getTopN() { return topN; }
    public void setTopN(Integer topN) { this.topN = topN; }
    public Integer getCoverDays() { return coverDays; }
    public void setCoverDays(Integer coverDays) { this.coverDays = coverDays; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getSkuCode() { return skuCode; }
    public void setSkuCode(String skuCode) { this.skuCode = skuCode; }
    public String getSuggestionNo() { return suggestionNo; }
    public void setSuggestionNo(String suggestionNo) { this.suggestionNo = suggestionNo; }

    public void mergeFrom(IntentSlots other) {
        if (other == null) {
            return;
        }
        if (salesWindowDays == null) {
            salesWindowDays = other.salesWindowDays;
        }
        if (topN == null) {
            topN = other.topN;
        }
        if (coverDays == null) {
            coverDays = other.coverDays;
        }
        if (blank(keyword)) {
            keyword = other.keyword;
        }
        if (blank(skuCode)) {
            skuCode = other.skuCode;
        }
        if (blank(suggestionNo)) {
            suggestionNo = other.suggestionNo;
        }
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
