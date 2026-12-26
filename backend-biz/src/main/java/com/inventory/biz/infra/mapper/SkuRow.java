package com.inventory.biz.infra.mapper;

public class SkuRow {
    private Long skuId;
    private String skuCode;
    private String spuName;
    private String spec;
    private Integer sellableQty;
    private Integer sales7d;
    private Integer sales30d;
    private Integer windowSales;

    public Long getSkuId() { return skuId; }
    public void setSkuId(Long skuId) { this.skuId = skuId; }
    public String getSkuCode() { return skuCode; }
    public void setSkuCode(String skuCode) { this.skuCode = skuCode; }
    public String getSpuName() { return spuName; }
    public void setSpuName(String spuName) { this.spuName = spuName; }
    public String getSpec() { return spec; }
    public void setSpec(String spec) { this.spec = spec; }
    public Integer getSellableQty() { return sellableQty; }
    public void setSellableQty(Integer sellableQty) { this.sellableQty = sellableQty; }
    public Integer getSales7d() { return sales7d; }
    public void setSales7d(Integer sales7d) { this.sales7d = sales7d; }
    public Integer getSales30d() { return sales30d; }
    public void setSales30d(Integer sales30d) { this.sales30d = sales30d; }
    public Integer getWindowSales() { return windowSales; }
    public void setWindowSales(Integer windowSales) { this.windowSales = windowSales; }
}
