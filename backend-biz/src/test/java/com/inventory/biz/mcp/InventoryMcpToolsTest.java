package com.inventory.biz.mcp;

import com.inventory.biz.domain.catalog.HotLowStockQueryService;
import com.inventory.biz.domain.ledger.InventoryLedgerService;
import com.inventory.biz.domain.replenish.SuggestionAppService;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class InventoryMcpToolsTest {
    @Test
    void toolListMustNotContainConfirm() {
        InventoryMcpTools tools = new InventoryMcpTools(
                mock(HotLowStockQueryService.class),
                mock(SuggestionAppService.class),
                mock(InventoryLedgerService.class)
        );
        List<String> names = tools.listTools().stream().map(item -> String.valueOf(item.get("name"))).toList();
        assertTrue(names.contains("createReplenishSuggestion"));
        assertFalse(names.contains("confirmSuggestion"));
        assertFalse(names.contains("increaseStock"));
        assertFalse(names.contains("updateStock"));
    }
}
