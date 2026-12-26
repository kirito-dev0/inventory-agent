package com.inventory.agent.runtime;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.agent.inventory.AgentRunContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class RunTraceService {
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public RunTraceService(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    public void record(String stepType, String title, Object detail) {
        try {
            AgentRunContext.Holder ctx = AgentRunContext.get();
            if (ctx == null || ctx.conversationId == null || ctx.runId == null) {
                return;
            }
            int seq = ++ctx.seq;
            String json = detail == null ? null : objectMapper.writeValueAsString(detail);
            jdbcTemplate.update(
                    "INSERT INTO run_step(conversation_id, run_id, seq, step_type, title, detail_json, created_at) VALUES (?,?,?,?,?,?,NOW())",
                    ctx.conversationId, ctx.runId, seq, stepType, title, json
            );
        } catch (Exception ignored) {
            // 对照记录失败不能影响对话主流程
        }
    }
}
