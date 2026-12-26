package com.inventory.biz.infra.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface LedgerMapper {
    int insert(LedgerRecord record);

    List<LedgerRecord> list(@Param("skuCode") String skuCode, @Param("suggestionNo") String suggestionNo);
}
