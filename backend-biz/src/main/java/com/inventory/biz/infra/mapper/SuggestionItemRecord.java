package com.inventory.biz.infra.mapper;

import java.math.BigDecimal;

public class SuggestionItemRecord {
    private Long id;
    private Long suggestionId;
    private Long skuId;
    private String skuCode;
    private Integer salesQty;
    private BigDecimal avgDailySales;
    private Integer stockBefore;
    private BigDecimal coverDaysBefore;
    private Integer suggestQty;
    private Integer stockAfterExpected;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getSuggestionId() { return suggestionId; }
    public void setSuggestionId(Long suggestionId) { this.suggestionId = suggestionId; }
    public Long getSkuId() { return skuId; }
    public void setSkuId(Long skuId) { this.skuId = skuId; }
    public String getSkuCode() { return skuCode; }
    public void setSkuCode(String skuCode) { this.skuCode = skuCode; }
    public Integer getSalesQty() { return salesQty; }
    public void setSalesQty(Integer salesQty) { this.salesQty = salesQty; }
    public BigDecimal getAvgDailySales() { return avgDailySales; }
    public void setAvgDailySales(BigDecimal avgDailySales) { this.avgDailySales = avgDailySales; }
    public Integer getStockBefore() { return stockBefore; }
    public void setStockBefore(Integer stockBefore) { this.stockBefore = stockBefore; }
    public BigDecimal getCoverDaysBefore() { return coverDaysBefore; }
    public void setCoverDaysBefore(BigDecimal coverDaysBefore) { this.coverDaysBefore = coverDaysBefore; }
    public Integer getSuggestQty() { return suggestQty; }
    public void setSuggestQty(Integer suggestQty) { this.suggestQty = suggestQty; }
    public Integer getStockAfterExpected() { return stockAfterExpected; }
    public void setStockAfterExpected(Integer stockAfterExpected) { this.stockAfterExpected = stockAfterExpected; }
}
