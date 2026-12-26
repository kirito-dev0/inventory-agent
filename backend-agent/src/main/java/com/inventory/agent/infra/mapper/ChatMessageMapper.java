package com.inventory.agent.infra.mapper;

import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ChatMessageMapper {
    int insert(ChatMessageRecord record);

    List<ChatMessageRecord> listByConversation(@Param("conversationId") String conversationId);

    int deleteAll();
}
