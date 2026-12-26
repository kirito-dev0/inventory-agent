package com.inventory.biz.infra.mapper;

import org.apache.ibatis.annotations.Param;

public interface StockMapper {
    StockRecord lockBySkuId(@Param("skuId") Long skuId);

    int updateQty(@Param("skuId") Long skuId, @Param("sellableQty") int sellableQty);
}
