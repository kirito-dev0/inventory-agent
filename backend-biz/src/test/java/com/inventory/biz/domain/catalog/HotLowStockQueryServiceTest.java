package com.inventory.biz.domain.catalog;

import com.inventory.biz.domain.QueryParams;
import com.inventory.biz.domain.replenish.ReplenishCalculator;
import com.inventory.biz.infra.mapper.SkuMapper;
import com.inventory.biz.infra.mapper.SkuRow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HotLowStockQueryServiceTest {
    private HotLowStockQueryService service;

    @BeforeEach
    void setUp() {
        SkuMapper mapper = mock(SkuMapper.class);
        when(mapper.listSkus(isNull(), anyInt())).thenReturn(List.of(
                row("TEE-WHITE-M", 70, 18),
                row("JEANS-BLUE-32", 49, 80),
                row("HAT-BEIGE", 8, 2),
                row("MUG-WHITE", 0, 15),
                row("TEE-BLACK-L", 63, 20),
                row("HOODIE-GREY-L", 56, 12),
                row("SHOES-WHITE-42", 45, 90),
                row("BAG-BLACK", 42, 70),
                row("TEE-WHITE-L", 28, 40),
                row("TEE-BLACK-M", 24, 36),
                row("PANTS-KHAKI-31", 21, 30),
                row("SHOES-BLACK-41", 18, 22)
        ));
        service = new HotLowStockQueryService(mapper, new ReplenishCalculator());
    }

    @Test
    void shouldKeepHotLowStockAndDropOthers() {
        List<String> codes = service.listHotLowStock(QueryParams.of(7, 10, 7))
                .stream().map(SkuView::getSkuCode).toList();
        assertTrue(codes.contains("TEE-WHITE-M"));
        assertFalse(codes.contains("JEANS-BLUE-32"));
        assertFalse(codes.contains("HAT-BEIGE"));
        assertFalse(codes.contains("MUG-WHITE"));
    }

    private SkuRow row(String code, int sales, int stock) {
        SkuRow row = new SkuRow();
        row.setSkuId((long) code.hashCode());
        row.setSkuCode(code);
        row.setSpuName(code);
        row.setSpec("-");
        row.setSales7d(sales);
        row.setSales30d(sales * 4);
        row.setWindowSales(sales);
        row.setSellableQty(stock);
        return row;
    }
}
