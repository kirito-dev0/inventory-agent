package com.inventory.biz.api;

import com.inventory.biz.domain.catalog.HotLowStockQueryService;
import com.inventory.biz.domain.catalog.SkuView;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/skus")
public class SkuController {
    private final HotLowStockQueryService queryService;

    public SkuController(HotLowStockQueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping
    public ApiResponse<Map<String, List<SkuView>>> list(@RequestParam(required = false) String keyword,
                                                        @RequestParam(defaultValue = "false") boolean hotLowStockOnly) {
        return ApiResponse.ok(Map.of("list", queryService.listSkus(keyword, hotLowStockOnly)));
    }

    @GetMapping("/{skuCode}")
    public ApiResponse<SkuView> detail(@PathVariable String skuCode) {
        return ApiResponse.ok(queryService.getSku(skuCode));
    }
}
