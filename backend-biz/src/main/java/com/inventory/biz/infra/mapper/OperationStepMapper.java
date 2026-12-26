package com.inventory.biz.infra.mapper;

import org.apache.ibatis.annotations.Param;

public interface OperationStepMapper {
    OperationStepRecord findByIdempotencyKey(@Param("idempotencyKey") String idempotencyKey);

    OperationStepRecord findByStepId(@Param("stepId") String stepId);

    int insert(OperationStepRecord record);

    int markSuccess(@Param("stepId") String stepId, @Param("resultJson") String resultJson);

    int markFailed(@Param("stepId") String stepId, @Param("resultJson") String resultJson);
}
