package com.inventory.biz.api;

import com.inventory.biz.domain.QueryParams;
import com.inventory.biz.domain.replenish.ConfirmResult;
import com.inventory.biz.domain.replenish.SuggestionAppService;
import com.inventory.biz.domain.replenish.SuggestionConfirmService;
import com.inventory.biz.domain.replenish.SuggestionView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/suggestions")
public class SuggestionController {
    private final SuggestionAppService suggestionAppService;
    private final SuggestionConfirmService suggestionConfirmService;

    public SuggestionController(SuggestionAppService suggestionAppService,
                                SuggestionConfirmService suggestionConfirmService) {
        this.suggestionAppService = suggestionAppService;
        this.suggestionConfirmService = suggestionConfirmService;
    }

    @GetMapping
    public ApiResponse<Map<String, List<SuggestionView>>> list() {
        return ApiResponse.ok(Map.of("list", suggestionAppService.list()));
    }

    @GetMapping("/{suggestionNo}")
    public ApiResponse<SuggestionView> detail(@PathVariable String suggestionNo) {
        return ApiResponse.ok(suggestionAppService.get(suggestionNo));
    }

    @PostMapping
    public ApiResponse<SuggestionView> create(@RequestBody(required = false) Map<String, Object> body) {
        Integer window = intVal(body, "salesWindowDays");
        Integer topN = intVal(body, "topN");
        Integer cover = intVal(body, "coverDays");
        return ApiResponse.ok(suggestionAppService.create(QueryParams.of(window, topN, cover), "CONSOLE", null, null));
    }

    @PostMapping("/{suggestionNo}/confirm")
    public ApiResponse<ConfirmResult> confirm(@PathVariable String suggestionNo,
                                              @RequestBody(required = false) Map<String, Object> body) {
        return ApiResponse.ok(suggestionConfirmService.confirm(suggestionNo));
    }

    @PostMapping("/{suggestionNo}/cancel")
    public ApiResponse<SuggestionView> cancel(@PathVariable String suggestionNo) {
        return ApiResponse.ok(suggestionAppService.cancel(suggestionNo));
    }

    private Integer intVal(Map<String, Object> body, String key) {
        if (body == null || body.get(key) == null) {
            return null;
        }
        return Integer.valueOf(String.valueOf(body.get(key)));
    }
}
