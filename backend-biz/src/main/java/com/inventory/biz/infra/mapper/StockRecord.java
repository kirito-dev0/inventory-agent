package com.inventory.biz.infra.mapper;

public class StockRecord {
    private Long skuId;
    private Integer sellableQty;
    private Integer version;

    public Long getSkuId() { return skuId; }
    public void setSkuId(Long skuId) { this.skuId = skuId; }
    public Integer getSellableQty() { return sellableQty; }
    public void setSellableQty(Integer sellableQty) { this.sellableQty = sellableQty; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
}
