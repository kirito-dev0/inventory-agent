package com.inventory.agent.infra.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface RunRecordMapper {
    int insert(RunRecord record);

    RunRecord findById(@Param("runId") String runId);

    RunRecord findRunning(@Param("conversationId") String conversationId);

    List<RunRecord> listByConversation(@Param("conversationId") String conversationId);

    int finish(@Param("runId") String runId,
               @Param("status") String status,
               @Param("replyText") String replyText,
               @Param("suggestionNo") String suggestionNo);

    int deleteAll();
}
