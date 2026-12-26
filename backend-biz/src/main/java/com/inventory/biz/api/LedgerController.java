package com.inventory.biz.api;

import com.inventory.biz.domain.ledger.InventoryLedgerService;
import com.inventory.biz.infra.mapper.LedgerRecord;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ledgers")
public class LedgerController {
    private final InventoryLedgerService ledgerService;

    public LedgerController(InventoryLedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping
    public ApiResponse<Map<String, List<LedgerRecord>>> list(@RequestParam(required = false) String skuCode,
                                                             @RequestParam(required = false) String suggestionNo) {
        return ApiResponse.ok(Map.of("list", ledgerService.list(skuCode, suggestionNo)));
    }
}
