package com.inventory.agent.api;

import com.inventory.agent.runtime.ChatHistoryService;
import com.inventory.agent.runtime.ConversationService;
import com.inventory.agent.runtime.ProgressEventService;
import com.inventory.agent.runtime.RunService;
import com.inventory.agent.infra.mapper.ConversationRecord;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ChatController {
    private final ConversationService conversationService;
    private final RunService runService;
    private final ProgressEventService progressEventService;
    private final ChatHistoryService chatHistoryService;

    public ChatController(ConversationService conversationService,
                          RunService runService,
                          ProgressEventService progressEventService,
                          ChatHistoryService chatHistoryService) {
        this.conversationService = conversationService;
        this.runService = runService;
        this.progressEventService = progressEventService;
        this.chatHistoryService = chatHistoryService;
    }

    @PostMapping("/chat/sessions")
    public ApiResponse<ConversationRecord> createSession() {
        return ApiResponse.ok(conversationService.getOrCreate());
    }

    @PostMapping("/chat/messages")
    public ApiResponse<Map<String, Object>> send(@RequestBody Map<String, String> body) {
        return ApiResponse.ok(runService.submit(body.get("conversationId"), body.get("query")));
    }

    @GetMapping("/chat/sessions/{conversationId}/events")
    public ApiResponse<Map<String, Object>> events(@PathVariable String conversationId,
                                                   @RequestParam(required = false) String cursor) {
        return ApiResponse.ok(Map.of("list", progressEventService.readAfter(conversationId, cursor)));
    }

    @GetMapping("/chat/sessions/{conversationId}/runtime")
    public ApiResponse<Map<String, Object>> runtime(@PathVariable String conversationId) {
        return ApiResponse.ok(progressEventService.runtime(conversationId));
    }

    @GetMapping("/history")
    public ApiResponse<Map<String, Object>> history(@RequestParam String conversationId) {
        return ApiResponse.ok(chatHistoryService.history(conversationId));
    }
}
