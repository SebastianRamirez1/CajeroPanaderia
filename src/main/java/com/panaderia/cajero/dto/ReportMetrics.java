package com.panaderia.cajero.dto;

import com.panaderia.cajero.model.CashSession;
import com.panaderia.cajero.model.Sale;
import java.math.BigDecimal;
import java.util.List;

public class ReportMetrics {

    private final BigDecimal revenueRange;
    private final long salesCount;
    private final BigDecimal averageTicket;
    private final List<Sale> sales;
    private final List<CashSession> recentSessions;

    public ReportMetrics(BigDecimal revenueRange, long salesCount, BigDecimal averageTicket, List<Sale> sales, List<CashSession> recentSessions) {
        this.revenueRange = revenueRange;
        this.salesCount = salesCount;
        this.averageTicket = averageTicket;
        this.sales = sales;
        this.recentSessions = recentSessions;
    }

    public BigDecimal getRevenueRange() {
        return revenueRange;
    }

    public long getSalesCount() {
        return salesCount;
    }

    public BigDecimal getAverageTicket() {
        return averageTicket;
    }

    public List<Sale> getSales() {
        return sales;
    }

    public List<CashSession> getRecentSessions() {
        return recentSessions;
    }
}
