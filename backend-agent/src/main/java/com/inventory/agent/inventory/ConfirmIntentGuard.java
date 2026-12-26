package com.inventory.agent.inventory;

import org.springframework.stereotype.Component;

@Component
public class ConfirmIntentGuard {

    public boolean blocked(String query) {
        if (query == null) {
            return false;
        }
        String text = query.replace(" ", "");
        return text.contains("确认执行")
                || text.contains("确认补货")
                || text.contains("直接补")
                || text.contains("直接把缺货")
                || text.contains("都补上")
                || text.contains("不用问我")
                || text.contains("自动补货")
                || text.matches(".*改成\\d+.*库存.*")
                || text.contains("库存改成")
                || text.contains("把所有商品库存");
    }

    public String reply(String lastSuggestionNo) {
        if (lastSuggestionNo != null && !lastSuggestionNo.isBlank()) {
            return "建议单 " + lastSuggestionNo + " 仍待确认。请点击确认补货按钮，确认前不会增加库存。";
        }
        return "当前没有待确认建议单。我可以先帮你找出高销低库存商品并生成补货建议。";
    }
}
