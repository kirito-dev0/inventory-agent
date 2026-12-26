package com.inventory.biz.domain.ledger;

import com.inventory.biz.domain.Ids;
import com.inventory.biz.infra.mapper.LedgerMapper;
import com.inventory.biz.infra.mapper.LedgerRecord;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InventoryLedgerService {
    private final LedgerMapper ledgerMapper;

    public InventoryLedgerService(LedgerMapper ledgerMapper) {
        this.ledgerMapper = ledgerMapper;
    }

    public void write(Long skuId, String skuCode, String changeType, int before, int delta, int after,
                      String suggestionNo, String stepId, String source) {
        LedgerRecord record = new LedgerRecord();
        record.setLedgerNo(Ids.ledgerNo());
        record.setSkuId(skuId);
        record.setSkuCode(skuCode);
        record.setChangeType(changeType);
        record.setQtyBefore(before);
        record.setQtyDelta(delta);
        record.setQtyAfter(after);
        record.setSuggestionNo(suggestionNo);
        record.setStepId(stepId);
        record.setSource(source);
        ledgerMapper.insert(record);
    }

    public List<LedgerRecord> list(String skuCode, String suggestionNo) {
        return ledgerMapper.list(skuCode, suggestionNo);
    }
}
