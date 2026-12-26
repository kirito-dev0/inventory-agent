package com.inventory.biz.domain.replenish;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class ReplenishCalculator {

    public BigDecimal avgDailySales(int windowSales, int windowDays) {
        if (windowDays <= 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(windowSales)
                .divide(BigDecimal.valueOf(windowDays), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal coverDays(int stock, BigDecimal avgDailySales) {
        if (avgDailySales == null || avgDailySales.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        return BigDecimal.valueOf(stock).divide(avgDailySales, 4, RoundingMode.HALF_UP);
    }

    public BigDecimal coverDaysDisplay(BigDecimal coverDays) {
        if (coverDays == null) {
            return null;
        }
        return coverDays.setScale(1, RoundingMode.HALF_UP);
    }

    public boolean insufficientCover(int stock, BigDecimal avgDailySales, int targetCoverDays) {
        BigDecimal cover = coverDays(stock, avgDailySales);
        return cover != null && cover.compareTo(BigDecimal.valueOf(targetCoverDays)) < 0;
    }

    public int suggestQty(int stock, BigDecimal avgDailySales, int targetCoverDays) {
        if (avgDailySales == null || avgDailySales.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        BigDecimal need = avgDailySales.multiply(BigDecimal.valueOf(targetCoverDays))
                .subtract(BigDecimal.valueOf(stock));
        if (need.compareTo(BigDecimal.ZERO) <= 0) {
            return 0;
        }
        return need.setScale(0, RoundingMode.CEILING).intValue();
    }
}
