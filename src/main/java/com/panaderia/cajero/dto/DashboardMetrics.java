package com.panaderia.cajero.dto;

import com.panaderia.cajero.model.Sale;
import java.math.BigDecimal;
import java.util.List;

public class DashboardMetrics {

    private final BigDecimal todayRevenue;
    private final long todaySalesCount;
    private final long activeProducts;
    private final List<Sale> recentSales;
    private final CashSessionSummary openCashSession;

    public DashboardMetrics(BigDecimal todayRevenue,
                            long todaySalesCount,
                            long activeProducts,
                            List<Sale> recentSales,
                            CashSessionSummary openCashSession) {
        this.todayRevenue = todayRevenue;
        this.todaySalesCount = todaySalesCount;
        this.activeProducts = activeProducts;
        this.recentSales = recentSales;
        this.openCashSession = openCashSession;
    }

    public BigDecimal getTodayRevenue() {
        return todayRevenue;
    }

    public long getTodaySalesCount() {
        return todaySalesCount;
    }

    public long getActiveProducts() {
        return activeProducts;
    }

    public List<Sale> getRecentSales() {
        return recentSales;
    }

    public CashSessionSummary getOpenCashSession() {
        return openCashSession;
    }
}
