package com.inventory.agent.runtime;

import com.inventory.agent.infra.mapper.ConversationMapper;
import com.inventory.agent.infra.mapper.ConversationRecord;
import org.springframework.stereotype.Service;

@Service
public class ConversationService {
    public static final String SHOP_ID = "10001";
    public static final String UID = "demo-operator";
    public static final String DEFAULT_CONVERSATION_ID = "c_10001_demo";

    private final ConversationMapper conversationMapper;

    public ConversationService(ConversationMapper conversationMapper) {
        this.conversationMapper = conversationMapper;
    }

    public ConversationRecord getOrCreate() {
        ConversationRecord existed = conversationMapper.findByShopUid(SHOP_ID, UID);
        if (existed != null) {
            return existed;
        }
        ConversationRecord record = new ConversationRecord();
        record.setConversationId(DEFAULT_CONVERSATION_ID);
        record.setShopId(SHOP_ID);
        record.setUid(UID);
        conversationMapper.insert(record);
        return conversationMapper.findById(DEFAULT_CONVERSATION_ID);
    }

    public ConversationRecord require(String conversationId) {
        ConversationRecord record = conversationMapper.findById(conversationId);
        if (record == null) {
            throw new AgentException("INVALID_PARAM", "会话不存在");
        }
        return record;
    }

    public void touch(ConversationRecord record) {
        conversationMapper.update(record);
    }
}
