package com.inventory.agent.runtime;

import com.inventory.agent.infra.mapper.ChatMessageMapper;
import com.inventory.agent.infra.mapper.ChatMessageRecord;
import com.inventory.agent.infra.mapper.ConversationRecord;
import com.inventory.agent.infra.mapper.RunRecord;
import com.inventory.agent.infra.mapper.RunRecordMapper;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ChatHistoryService {
    private final ConversationService conversationService;
    private final ChatMessageMapper chatMessageMapper;
    private final RunRecordMapper runRecordMapper;

    public ChatHistoryService(ConversationService conversationService,
                              ChatMessageMapper chatMessageMapper,
                              RunRecordMapper runRecordMapper) {
        this.conversationService = conversationService;
        this.chatMessageMapper = chatMessageMapper;
        this.runRecordMapper = runRecordMapper;
    }

    public void append(String conversationId, String runId, String role, String content) {
        ChatMessageRecord record = new ChatMessageRecord();
        record.setConversationId(conversationId);
        record.setRunId(runId);
        record.setRole(role);
        record.setContent(content);
        chatMessageMapper.insert(record);
    }

    public String previousUserQuery(String conversationId) {
        List<ChatMessageRecord> messages = chatMessageMapper.listByConversation(conversationId);
        String latest = null;
        String previous = null;
        for (ChatMessageRecord message : messages) {
            if ("USER".equals(message.getRole())) {
                previous = latest;
                latest = message.getContent();
            }
        }
        return previous;
    }

    public Map<String, Object> history(String conversationId) {
        ConversationRecord conversation = conversationService.require(conversationId);
        List<ChatMessageRecord> messages = chatMessageMapper.listByConversation(conversationId);
        List<RunRecord> runs = runRecordMapper.listByConversation(conversationId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("conversation", conversation);
        data.put("messages", messages);
        data.put("runs", runs);
        return data;
    }
}
