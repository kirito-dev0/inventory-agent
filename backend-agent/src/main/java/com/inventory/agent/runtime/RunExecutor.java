package com.inventory.agent.runtime;

import com.inventory.agent.infra.mapper.ConversationRecord;
import com.inventory.agent.infra.mapper.RunRecordMapper;
import com.inventory.agent.inventory.AgentRunContext;
import com.inventory.agent.inventory.InventoryBizAgent;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class RunExecutor {
    private final ConversationService conversationService;
    private final ChatHistoryService chatHistoryService;
    private final ProgressEventService progressEventService;
    private final RunRecordMapper runRecordMapper;
    private final InventoryBizAgent inventoryBizAgent;
    private final RunTraceService runTraceService;

    public RunExecutor(ConversationService conversationService,
                       ChatHistoryService chatHistoryService,
                       ProgressEventService progressEventService,
                       RunRecordMapper runRecordMapper,
                       InventoryBizAgent inventoryBizAgent,
                       RunTraceService runTraceService) {
        this.conversationService = conversationService;
        this.chatHistoryService = chatHistoryService;
        this.progressEventService = progressEventService;
        this.runRecordMapper = runRecordMapper;
        this.inventoryBizAgent = inventoryBizAgent;
        this.runTraceService = runTraceService;
    }

    @Async
    public void execute(String conversationId, String runId, String query) {
        AgentRunContext.start(conversationId, runId);
        try {
            progressEventService.append(conversationId, "PROGRESS", runId, "正在处理", null, null);
            ConversationRecord conversation = conversationService.require(conversationId);
            String previousQuery = chatHistoryService.previousUserQuery(conversationId);
            runTraceService.record("USER", "收到用户问题", java.util.Map.of(
                    "query", query,
                    "previousQuery", previousQuery == null ? "" : previousQuery,
                    "lastSuggestionNo", conversation.getLastSuggestionNo() == null ? "" : conversation.getLastSuggestionNo(),
                    "lastSkuCode", conversation.getLastSkuCode() == null ? "" : conversation.getLastSkuCode()
            ));
            String reply = inventoryBizAgent.handle(query, conversation, previousQuery, message ->
                    progressEventService.append(conversationId, "PROGRESS", runId, message, null, null));
            AgentRunContext.Holder ctx = AgentRunContext.get();
            if (ctx.suggestionNo != null) {
                conversation.setLastSuggestionNo(ctx.suggestionNo);
                progressEventService.append(conversationId, "CONFIRM_CARD", runId, "已生成确认卡", ctx.suggestionNo, ctx.suggestionPayload);
            }
            runTraceService.record("REPLY", "最终回复写入会话", java.util.Map.of(
                    "reply", reply,
                    "suggestionNo", ctx.suggestionNo == null ? "" : ctx.suggestionNo
            ));
            chatHistoryService.append(conversationId, runId, "ASSISTANT", reply);
            runRecordMapper.finish(runId, "SUCCEEDED", reply, ctx.suggestionNo);
            conversation.setLastRunId(runId);
            conversationService.touch(conversation);
            progressEventService.append(conversationId, "ASSISTANT_REPLY", runId, reply, ctx.suggestionNo, null);
            progressEventService.append(conversationId, "RUN_SUCCEEDED", runId, "本轮结束", ctx.suggestionNo, null);
        } catch (Exception ex) {
            String message = ex.getMessage() == null ? "处理失败" : ex.getMessage();
            runTraceService.record("FAIL", "本轮失败", java.util.Map.of("error", message));
            chatHistoryService.append(conversationId, runId, "ASSISTANT", message);
            runRecordMapper.finish(runId, "FAILED", message, null);
            try {
                progressEventService.append(conversationId, "RUN_FAILED", runId, message, null, null);
            } catch (Exception ignored) {
            }
        } finally {
            AgentRunContext.clear();
        }
    }
}
