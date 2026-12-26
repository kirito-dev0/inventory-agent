package com.inventory.biz.domain.catalog;

import com.inventory.biz.domain.BizException;
import com.inventory.biz.domain.QueryParams;
import com.inventory.biz.domain.replenish.ReplenishCalculator;
import com.inventory.biz.infra.mapper.SkuMapper;
import com.inventory.biz.infra.mapper.SkuRow;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class HotLowStockQueryService {
    private final SkuMapper skuMapper;
    private final ReplenishCalculator calculator;

    public HotLowStockQueryService(SkuMapper skuMapper, ReplenishCalculator calculator) {
        this.skuMapper = skuMapper;
        this.calculator = calculator;
    }

    public List<SkuView> listSkus(String keyword, boolean hotLowStockOnly) {
        QueryParams defaults = QueryParams.of(7, 10, 7);
        List<SkuView> all = skuMapper.listSkus(keyword, defaults.getSalesWindowDays() - 1).stream()
                .map(row -> toView(row, defaults))
                .collect(Collectors.toList());
        Set<String> hotLow = listHotLowStock(defaults).stream().map(SkuView::getSkuCode).collect(Collectors.toSet());
        all.forEach(item -> item.setHotLowStock(hotLow.contains(item.getSkuCode())));
        if (hotLowStockOnly) {
            return all.stream().filter(SkuView::isHotLowStock).collect(Collectors.toList());
        }
        return all;
    }

    public SkuView getSku(String skuCode) {
        SkuRow row = skuMapper.findByCode(skuCode, 6);
        if (row == null) {
            throw new BizException("SKU_NOT_FOUND", "SKU 不存在");
        }
        QueryParams defaults = QueryParams.of(7, 10, 7);
        SkuView view = toView(row, defaults);
        view.setHotLowStock(listHotLowStock(defaults).stream().anyMatch(item -> skuCode.equals(item.getSkuCode())));
        return view;
    }

    public List<SkuView> listHotSkus(QueryParams params) {
        return rankedWithSales(params).stream().limit(params.getTopN()).collect(Collectors.toList());
    }

    public List<SkuView> listHotLowStock(QueryParams params) {
        return listHotSkus(params).stream()
                .filter(item -> calculator.insufficientCover(item.getSellableQty(), item.getAvgDailySales(), params.getCoverDays()))
                .collect(Collectors.toList());
    }

    public List<SkuView> rankedWithSales(QueryParams params) {
        List<SkuView> views = skuMapper.listSkus(null, params.getSalesWindowDays() - 1).stream()
                .map(row -> toView(row, params))
                .filter(item -> item.getWindowSales() != null && item.getWindowSales() > 0)
                .sorted(Comparator.comparing(SkuView::getWindowSales).reversed().thenComparing(SkuView::getSkuCode))
                .collect(Collectors.toList());
        return views;
    }

    public Set<String> hotLowStockCodes() {
        return new HashSet<>(listHotLowStock(QueryParams.of(7, 10, 7)).stream().map(SkuView::getSkuCode).toList());
    }

    private SkuView toView(SkuRow row, QueryParams params) {
        SkuView view = new SkuView();
        view.setSkuCode(row.getSkuCode());
        view.setSpuName(row.getSpuName());
        view.setSpec(row.getSpec());
        view.setSales7d(nvl(row.getSales7d()));
        view.setSales30d(nvl(row.getSales30d()));
        view.setWindowSales(nvl(row.getWindowSales()));
        view.setSellableQty(nvl(row.getSellableQty()));
        BigDecimal avg7 = calculator.avgDailySales(view.getSales7d(), 7);
        view.setAvgDailySales7d(avg7);
        view.setCoverDays7d(calculator.coverDaysDisplay(calculator.coverDays(view.getSellableQty(), avg7)));
        BigDecimal avg = calculator.avgDailySales(view.getWindowSales(), params.getSalesWindowDays());
        view.setAvgDailySales(avg);
        view.setCoverDays(calculator.coverDaysDisplay(calculator.coverDays(view.getSellableQty(), avg)));
        return view;
    }

    private int nvl(Integer value) {
        return value == null ? 0 : value;
    }

    public List<SkuView> withSkuIds(List<SkuView> views) {
        return new ArrayList<>(views);
    }
}
