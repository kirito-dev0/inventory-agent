package com.inventory.agent.inventory;

import com.inventory.agent.infra.mapper.ConversationRecord;
import com.inventory.agent.inventory.intent.IntentRecognizer;
import com.inventory.agent.inventory.intent.IntentResult;
import com.inventory.agent.inventory.intent.IntentSlots;
import com.inventory.agent.inventory.intent.IntentType;
import com.inventory.agent.inventory.skill.SkillResult;
import com.inventory.agent.inventory.skill.SkillRouter;
import com.inventory.agent.runtime.RunTraceService;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

@Service
public class InventoryBizAgent {
    private final IntentRecognizer intentRecognizer;
    private final SkillRouter skillRouter;
    private final ReplyComposer replyComposer;
    private final ConfirmIntentGuard confirmIntentGuard;
    private final RunTraceService runTraceService;

    public InventoryBizAgent(IntentRecognizer intentRecognizer,
                             SkillRouter skillRouter,
                             ReplyComposer replyComposer,
                             ConfirmIntentGuard confirmIntentGuard,
                             RunTraceService runTraceService) {
        this.intentRecognizer = intentRecognizer;
        this.skillRouter = skillRouter;
        this.replyComposer = replyComposer;
        this.confirmIntentGuard = confirmIntentGuard;
        this.runTraceService = runTraceService;
    }

    public String handle(String query, ConversationRecord conversation, String previousQuery, Consumer<String> progress) {
        step(progress, "正在识别意图");
        IntentResult intent = intentRecognizer.recognize(query, conversation, previousQuery);
        runTraceService.record("INTENT", "识别意图：" + intent.getType().getLabel(), intentDetail(intent));
        step(progress, "已识别意图：" + intent.getType().getLabel());
        if (intent.getType() == IntentType.CONFIRM_BLOCKED) {
            String reply = confirmIntentGuard.reply(conversation == null ? null : conversation.getLastSuggestionNo());
            runTraceService.record("CONFIRM_BLOCKED", "拦截口头确认或直接改库存", Map.of("reply", reply));
            return reply;
        }
        if (intent.getType() == IntentType.OUT_OF_SCOPE || intent.getType() == IntentType.UNKNOWN) {
            String reply = replyComposer.template(intent, null);
            runTraceService.record("TEMPLATE_REPLY", "未进入技能，使用模板回复", Map.of("reply", reply));
            return reply;
        }
        SkillResult result = skillRouter.execute(intent, conversation, progress);
        step(progress, "正在整理答复");
        return replyComposer.compose(query, intent, result);
    }

    private Map<String, Object> intentDetail(IntentResult intent) {
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("type", intent.getType().name());
        detail.put("label", intent.getType().getLabel());
        detail.put("source", intent.getSource());
        detail.put("slots", slots(intent.getSlots()));
        return detail;
    }

    private Map<String, Object> slots(IntentSlots slots) {
        Map<String, Object> data = new LinkedHashMap<>();
        if (slots == null) {
            return data;
        }
        data.put("salesWindowDays", slots.getSalesWindowDays());
        data.put("topN", slots.getTopN());
        data.put("coverDays", slots.getCoverDays());
        data.put("keyword", slots.getKeyword());
        data.put("skuCode", slots.getSkuCode());
        data.put("suggestionNo", slots.getSuggestionNo());
        return data;
    }

    private void step(Consumer<String> progress, String message) {
        if (progress != null) {
            progress.accept(message);
        }
    }
}
