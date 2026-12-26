package com.inventory.agent.inventory.skill;

import com.inventory.agent.infra.mapper.ConversationRecord;
import com.inventory.agent.inventory.intent.IntentResult;
import com.inventory.agent.inventory.intent.IntentType;
import com.inventory.agent.runtime.AgentException;
import com.inventory.agent.runtime.RunTraceService;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@Component
public class SkillRouter {
    private final Map<IntentType, InventorySkill> skills = new EnumMap<>(IntentType.class);
    private final RunTraceService runTraceService;

    public SkillRouter(List<InventorySkill> skillList, RunTraceService runTraceService) {
        this.runTraceService = runTraceService;
        for (InventorySkill skill : skillList) {
            skills.put(skill.type(), skill);
        }
    }

    public SkillResult execute(IntentResult intent, ConversationRecord conversation, Consumer<String> progress) {
        InventorySkill skill = skills.get(intent.getType());
        if (skill == null) {
            throw new AgentException("INVALID_PARAM", "当前意图没有对应技能");
        }
        if (progress != null) {
            progress.accept("正在执行：" + intent.getType().getLabel());
        }
        SkillResult result = skill.execute(intent, conversation);
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("intent", intent.getType().name());
        detail.put("success", result != null && result.isSuccess());
        detail.put("data", result == null ? null : result.getData());
        detail.put("errorMessage", result == null ? null : result.getErrorMessage());
        runTraceService.record("SKILL", "执行技能：" + intent.getType().getLabel(), detail);
        return result;
    }
}
