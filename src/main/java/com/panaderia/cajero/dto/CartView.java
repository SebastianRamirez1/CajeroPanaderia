package com.panaderia.cajero.dto;

import java.math.BigDecimal;
import java.util.List;

public class CartView {

    private final List<CartItem> items;
    private final BigDecimal subtotal;
    private final BigDecimal tax;
    private final BigDecimal total;

    public CartView(List<CartItem> items, BigDecimal subtotal, BigDecimal tax, BigDecimal total) {
        this.items = items;
        this.subtotal = subtotal;
        this.tax = tax;
        this.total = total;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getTax() {
        return tax;
    }

    public BigDecimal getTotal() {
        return total;
    }
}
