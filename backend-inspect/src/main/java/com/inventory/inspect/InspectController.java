package com.inventory.inspect;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class InspectController {
    private final InspectService inspectService;

    public InspectController(InspectService inspectService) {
        this.inspectService = inspectService;
    }

    @GetMapping("/snapshot")
    public ApiResponse<Map<String, Object>> snapshot(@RequestParam(required = false) String conversationId) {
        return ApiResponse.ok(inspectService.snapshot(conversationId));
    }

    @GetMapping("/tables")
    public ApiResponse<List<Map<String, Object>>> tables() {
        return ApiResponse.ok(inspectService.tables());
    }

    @GetMapping("/tables/{name}")
    public ApiResponse<Map<String, Object>> table(@PathVariable String name,
                                                  @RequestParam(required = false) Integer limit) {
        return ApiResponse.ok(inspectService.table(name, limit));
    }

    @GetMapping("/redis")
    public ApiResponse<Map<String, Object>> redis() {
        return ApiResponse.ok(inspectService.redis());
    }

    @GetMapping("/timeline")
    public ApiResponse<Map<String, Object>> timeline(@RequestParam(required = false) String conversationId) {
        String cid = conversationId == null || conversationId.isBlank() ? "c_10001_demo" : conversationId;
        return ApiResponse.ok(inspectService.timeline(cid));
    }
}
