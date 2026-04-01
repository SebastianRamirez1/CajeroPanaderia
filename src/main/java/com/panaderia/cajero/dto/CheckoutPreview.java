package com.panaderia.cajero.dto;

import java.math.BigDecimal;

public class CheckoutPreview {

    private final BigDecimal total;
    private final BigDecimal amountReceived;
    private final BigDecimal changeDue;

    public CheckoutPreview(BigDecimal total, BigDecimal amountReceived, BigDecimal changeDue) {
        this.total = total;
        this.amountReceived = amountReceived;
        this.changeDue = changeDue;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public BigDecimal getAmountReceived() {
        return amountReceived;
    }

    public BigDecimal getChangeDue() {
        return changeDue;
    }
}
