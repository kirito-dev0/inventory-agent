package com.inventory.agent.inventory.intent;

import org.springframework.stereotype.Component;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class QueryParamExtractor {
    private static final Pattern TOP_N = Pattern.compile("(?i)(?:top\\s*|前)(\\d+)");
    private static final Pattern COVER_DAYS = Pattern.compile("(?:目标可售|可售|覆盖)\\s*(\\d+)\\s*天");
    private static final Pattern COVER_BY = Pattern.compile("按\\s*(\\d+)\\s*天");
    private static final Pattern SUGGESTION_NO = Pattern.compile("RS\\d{6,}");
    private static final Pattern SKU_CODE = Pattern.compile("[A-Z][A-Z0-9]*(?:-[A-Z0-9]+)+");

    public IntentSlots extract(String query) {
        IntentSlots slots = new IntentSlots();
        if (query == null || query.isBlank()) {
            return slots;
        }
        String text = query;
        String compact = text.replace(" ", "");
        if (compact.contains("30日") || compact.contains("近30") || compact.contains("30天销量")) {
            slots.setSalesWindowDays(30);
        }
        Matcher top = TOP_N.matcher(text);
        if (top.find()) {
            slots.setTopN(Integer.parseInt(top.group(1)));
        }
        Matcher cover = COVER_DAYS.matcher(text);
        if (cover.find()) {
            slots.setCoverDays(Integer.parseInt(cover.group(1)));
        } else {
            Matcher coverBy = COVER_BY.matcher(text);
            if (coverBy.find()) {
                slots.setCoverDays(Integer.parseInt(coverBy.group(1)));
            }
        }
        String upper = text.toUpperCase();
        Matcher suggestion = SUGGESTION_NO.matcher(upper);
        if (suggestion.find()) {
            slots.setSuggestionNo(suggestion.group());
        }
        Matcher sku = SKU_CODE.matcher(upper);
        if (sku.find()) {
            slots.setSkuCode(sku.group());
            slots.setKeyword(sku.group());
        }
        return slots;
    }
}
