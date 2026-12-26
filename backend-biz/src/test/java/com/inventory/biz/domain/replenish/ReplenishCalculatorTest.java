package com.inventory.biz.domain.replenish;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReplenishCalculatorTest {
    private final ReplenishCalculator calculator = new ReplenishCalculator();

    @Test
    void sampleSkuShouldSuggest52() {
        BigDecimal avg = calculator.avgDailySales(70, 7);
        assertEquals(new BigDecimal("10.00"), avg);
        assertEquals(52, calculator.suggestQty(18, avg, 7));
    }
}
