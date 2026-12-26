package com.inventory.biz.domain.replenish;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.biz.domain.BizException;
import com.inventory.biz.domain.ledger.InventoryLedgerService;
import com.inventory.biz.infra.mapper.OperationStepMapper;
import com.inventory.biz.infra.mapper.OperationStepRecord;
import com.inventory.biz.infra.mapper.StockMapper;
import com.inventory.biz.infra.mapper.StockRecord;
import com.inventory.biz.infra.mapper.SuggestionItemRecord;
import com.inventory.biz.infra.mapper.SuggestionMapper;
import com.inventory.biz.infra.mapper.SuggestionRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SuggestionConfirmServiceTest {
    private SuggestionMapper suggestionMapper;
    private StockMapper stockMapper;
    private OperationStepMapper stepMapper;
    private InventoryLedgerService ledgerService;
    private SuggestionConfirmService service;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        suggestionMapper = mock(SuggestionMapper.class);
        stockMapper = mock(StockMapper.class);
        stepMapper = mock(OperationStepMapper.class);
        ledgerService = mock(InventoryLedgerService.class);
        service = new SuggestionConfirmService(suggestionMapper, stockMapper, stepMapper, ledgerService, objectMapper);
    }

    @Test
    void confirmShouldIncreaseStockAndWriteLedger() {
        SuggestionRecord suggestion = suggestion("PENDING_CONFIRM");
        when(stepMapper.findByIdempotencyKey(anyString())).thenReturn(null);
        when(suggestionMapper.lockByNo("RS1")).thenReturn(suggestion);
        when(suggestionMapper.listItems(1L)).thenReturn(List.of(item()));
        StockRecord stock = new StockRecord();
        stock.setSkuId(9L);
        stock.setSellableQty(18);
        when(stockMapper.lockBySkuId(9L)).thenReturn(stock);

        ConfirmResult result = service.confirm("RS1");
        assertEquals(70, result.getItems().get(0).getQtyAfter());
        verify(stockMapper).updateQty(9L, 70);
        verify(ledgerService).write(eq(9L), eq("TEE-WHITE-M"), eq("REPLENISH"), eq(18), eq(52), eq(70), eq("RS1"), anyString(), eq("BUTTON"));
    }

    @Test
    void repeatedConfirmShouldNotIncreaseAgain() throws Exception {
        ConfirmResult previous = new ConfirmResult();
        previous.setSuggestionNo("RS1");
        previous.setStepId("step_1");
        OperationStepRecord existed = new OperationStepRecord();
        existed.setStatus("SUCCESS");
        existed.setResultJson(objectMapper.writeValueAsString(previous));
        when(stepMapper.findByIdempotencyKey(anyString())).thenReturn(existed);

        ConfirmResult result = service.confirm("RS1");
        assertTrue(result.isAlreadyExecuted());
        verify(stockMapper, never()).updateQty(anyLong(), anyInt());
    }

    @Test
    void cancelledSuggestionCannotConfirm() {
        when(stepMapper.findByIdempotencyKey(anyString())).thenReturn(null);
        when(suggestionMapper.lockByNo("RS1")).thenReturn(suggestion("CANCELLED"));
        BizException ex = assertThrows(BizException.class, () -> service.confirm("RS1"));
        assertEquals("SUGGESTION_CANCELLED", ex.getCode());
    }

    private SuggestionRecord suggestion(String status) {
        SuggestionRecord record = new SuggestionRecord();
        record.setId(1L);
        record.setSuggestionNo("RS1");
        record.setStatus(status);
        return record;
    }

    private SuggestionItemRecord item() {
        SuggestionItemRecord item = new SuggestionItemRecord();
        item.setSkuId(9L);
        item.setSkuCode("TEE-WHITE-M");
        item.setSuggestQty(52);
        return item;
    }
}
