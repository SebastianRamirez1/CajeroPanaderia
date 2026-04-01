package com.panaderia.cajero.dto;

import com.panaderia.cajero.model.CashSession;
import java.math.BigDecimal;

public class CashSessionSummary {

    private final CashSession session;
    private final BigDecimal salesTotal;

    public CashSessionSummary(CashSession session, BigDecimal salesTotal) {
        this.session = session;
        this.salesTotal = salesTotal;
    }

    public CashSession getSession() {
        return session;
    }

    public BigDecimal getSalesTotal() {
        return salesTotal;
    }
}
