package com.inventory.biz.infra.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SkuMapper {
    List<SkuRow> listSkus(@Param("keyword") String keyword, @Param("offsetDays") int offsetDays);

    SkuRow findByCode(@Param("skuCode") String skuCode, @Param("offsetDays") int offsetDays);

    int countSku();
}
