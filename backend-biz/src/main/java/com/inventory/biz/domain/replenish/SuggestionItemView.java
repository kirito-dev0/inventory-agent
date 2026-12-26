package com.inventory.biz.domain.replenish;

import java.math.BigDecimal;

public class SuggestionItemView {
    private String skuCode;
    private Integer salesQty;
    private BigDecimal avgDailySales;
    private Integer stockBefore;
    private BigDecimal coverDaysBefore;
    private Integer suggestQty;
    private Integer stockAfterExpected;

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
