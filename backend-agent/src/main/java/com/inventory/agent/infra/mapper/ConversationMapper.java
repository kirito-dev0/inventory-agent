package com.inventory.agent.infra.mapper;

import org.apache.ibatis.annotations.Param;

public interface ConversationMapper {
    ConversationRecord findById(@Param("conversationId") String conversationId);

    ConversationRecord findByShopUid(@Param("shopId") String shopId, @Param("uid") String uid);

    int insert(ConversationRecord record);

    int update(ConversationRecord record);

    int deleteAll();
}
