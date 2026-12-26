package com.inventory.biz.domain.catalog;

import java.math.BigDecimal;

public class SkuView {
    private String skuCode;
    private String spuName;
    private String spec;
    private Integer sales7d;
    private Integer sales30d;
    private Integer windowSales;
    private Integer sellableQty;
    private BigDecimal avgDailySales7d;
    private BigDecimal coverDays7d;
    private BigDecimal avgDailySales;
    private BigDecimal coverDays;
    private boolean hotLowStock;

    public String getSkuCode() { return skuCode; }
    public void setSkuCode(String skuCode) { this.skuCode = skuCode; }
    public String getSpuName() { return spuName; }
    public void setSpuName(String spuName) { this.spuName = spuName; }
    public String getSpec() { return spec; }
    public void setSpec(String spec) { this.spec = spec; }
    public Integer getSales7d() { return sales7d; }
    public void setSales7d(Integer sales7d) { this.sales7d = sales7d; }
    public Integer getSales30d() { return sales30d; }
    public void setSales30d(Integer sales30d) { this.sales30d = sales30d; }
    public Integer getWindowSales() { return windowSales; }
    public void setWindowSales(Integer windowSales) { this.windowSales = windowSales; }
    public Integer getSellableQty() { return sellableQty; }
    public void setSellableQty(Integer sellableQty) { this.sellableQty = sellableQty; }
    public BigDecimal getAvgDailySales7d() { return avgDailySales7d; }
    public void setAvgDailySales7d(BigDecimal avgDailySales7d) { this.avgDailySales7d = avgDailySales7d; }
    public BigDecimal getCoverDays7d() { return coverDays7d; }
    public void setCoverDays7d(BigDecimal coverDays7d) { this.coverDays7d = coverDays7d; }
    public BigDecimal getAvgDailySales() { return avgDailySales; }
    public void setAvgDailySales(BigDecimal avgDailySales) { this.avgDailySales = avgDailySales; }
    public BigDecimal getCoverDays() { return coverDays; }
    public void setCoverDays(BigDecimal coverDays) { this.coverDays = coverDays; }
    public boolean isHotLowStock() { return hotLowStock; }
    public void setHotLowStock(boolean hotLowStock) { this.hotLowStock = hotLowStock; }
}
