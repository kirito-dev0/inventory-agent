package com.inventory.agent.runtime;

import com.inventory.agent.infra.mapper.ConversationRecord;
import com.inventory.agent.infra.mapper.RunRecord;
import com.inventory.agent.infra.mapper.RunRecordMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class RunService {
    private final ConversationService conversationService;
    private final RunRecordMapper runRecordMapper;
    private final ChatHistoryService chatHistoryService;
    private final ProgressEventService progressEventService;
    private final RunExecutor runExecutor;

    public RunService(ConversationService conversationService,
                      RunRecordMapper runRecordMapper,
                      ChatHistoryService chatHistoryService,
                      ProgressEventService progressEventService,
                      RunExecutor runExecutor) {
        this.conversationService = conversationService;
        this.runRecordMapper = runRecordMapper;
        this.chatHistoryService = chatHistoryService;
        this.progressEventService = progressEventService;
        this.runExecutor = runExecutor;
    }

    @Transactional
    public Map<String, Object> submit(String conversationId, String query) {
        if (query == null || query.isBlank()) {
            throw new AgentException("INVALID_PARAM", "问题不能为空");
        }
        ConversationRecord conversation = conversationId == null || conversationId.isBlank()
                ? conversationService.getOrCreate()
                : conversationService.require(conversationId);
        if (runRecordMapper.findRunning(conversation.getConversationId()) != null) {
            throw new AgentException("RUN_IN_PROGRESS", "当前会话已有进行中的处理");
        }
        String runId = "run_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        RunRecord run = new RunRecord();
        run.setRunId(runId);
        run.setConversationId(conversation.getConversationId());
        run.setQueryText(query);
        run.setStatus("RUNNING");
        runRecordMapper.insert(run);
        chatHistoryService.append(conversation.getConversationId(), runId, "USER", query);
        conversation.setLastQuery(query);
        conversation.setLastRunId(runId);
        conversationService.touch(conversation);
        progressEventService.append(conversation.getConversationId(), "RUN_STARTED", runId, "开始处理", null, null);
        runExecutor.execute(conversation.getConversationId(), runId, query);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("conversationId", conversation.getConversationId());
        data.put("runId", runId);
        data.put("status", "RUNNING");
        return data;
    }
}
