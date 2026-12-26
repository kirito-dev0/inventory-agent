package com.inventory.agent.api;

import com.inventory.agent.infra.mapper.ChatMessageMapper;
import com.inventory.agent.infra.mapper.ConversationMapper;
import com.inventory.agent.infra.mapper.RunRecordMapper;
import com.inventory.agent.runtime.ConversationService;
import com.inventory.agent.runtime.ProgressEventService;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/demo")
public class AgentDemoController {
    private final ConversationMapper conversationMapper;
    private final RunRecordMapper runRecordMapper;
    private final ChatMessageMapper chatMessageMapper;
    private final ProgressEventService progressEventService;
    private final JdbcTemplate jdbcTemplate;

    public AgentDemoController(ConversationMapper conversationMapper,
                               RunRecordMapper runRecordMapper,
                               ChatMessageMapper chatMessageMapper,
                               ProgressEventService progressEventService,
                               JdbcTemplate jdbcTemplate) {
        this.conversationMapper = conversationMapper;
        this.runRecordMapper = runRecordMapper;
        this.chatMessageMapper = chatMessageMapper;
        this.progressEventService = progressEventService;
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostMapping("/reset")
    public ApiResponse<Map<String, Boolean>> reset() {
        chatMessageMapper.deleteAll();
        jdbcTemplate.update("DELETE FROM run_step");
        runRecordMapper.deleteAll();
        conversationMapper.deleteAll();
        progressEventService.clear(ConversationService.DEFAULT_CONVERSATION_ID);
        return ApiResponse.ok(Map.of("reset", true));
    }
}
