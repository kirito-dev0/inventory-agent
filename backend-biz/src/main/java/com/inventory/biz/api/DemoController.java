package com.inventory.biz.api;

import com.inventory.biz.domain.BizException;
import com.inventory.biz.domain.demo.DemoResetService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/demo")
public class DemoController {
    private final DemoResetService demoResetService;

    public DemoController(DemoResetService demoResetService) {
        this.demoResetService = demoResetService;
    }

    @PostMapping("/reset")
    public ApiResponse<Map<String, Boolean>> reset(@RequestBody Map<String, Object> body) {
        boolean confirmed = body != null && (Boolean.TRUE.equals(body.get("confirm"))
                || "true".equalsIgnoreCase(String.valueOf(body.get("confirm"))));
        if (!confirmed) {
            throw new BizException("INVALID_PARAM", "重置需要二次确认");
        }
        demoResetService.reset();
        return ApiResponse.ok(Map.of("reset", true));
    }
}
