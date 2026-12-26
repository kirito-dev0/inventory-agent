package com.inventory.biz.domain;

public class QueryParams {
    private int salesWindowDays = 7;
    private int topN = 10;
    private int coverDays = 7;

    public static QueryParams of(Integer salesWindowDays, Integer topN, Integer coverDays) {
        QueryParams params = new QueryParams();
        if (salesWindowDays != null) {
            params.salesWindowDays = salesWindowDays;
        }
        if (topN != null) {
            params.topN = topN;
        }
        if (coverDays != null) {
            params.coverDays = coverDays;
        }
        params.validate();
        return params;
    }

    public void validate() {
        if (salesWindowDays != 7 && salesWindowDays != 30) {
            throw new BizException("INVALID_PARAM", "销量窗口仅支持 7 或 30");
        }
        if (topN < 1) {
            throw new BizException("INVALID_PARAM", "Top N 必须大于 0");
        }
        if (topN > 20) {
            topN = 20;
        }
        if (coverDays < 1 || coverDays > 30) {
            throw new BizException("INVALID_PARAM", "目标可售天数必须在 1～30");
        }
    }

    public int getSalesWindowDays() { return salesWindowDays; }
    public int getTopN() { return topN; }
    public int getCoverDays() { return coverDays; }
}
