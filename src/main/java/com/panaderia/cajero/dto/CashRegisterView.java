package com.panaderia.cajero.dto;

import com.panaderia.cajero.model.CashSession;
import com.panaderia.cajero.model.Product;
import com.panaderia.cajero.model.Sale;
import java.util.List;

public class CashRegisterView {

    private final List<Product> products;
    private final CartView cart;
    private final CashSession openSession;
    private final List<Sale> pendingTickets;

    public CashRegisterView(List<Product> products, CartView cart, CashSession openSession, List<Sale> pendingTickets) {
        this.products = products;
        this.cart = cart;
        this.openSession = openSession;
        this.pendingTickets = pendingTickets;
    }

    public List<Product> getProducts() {
        return products;
    }

    public CartView getCart() {
        return cart;
    }

    public CashSession getOpenSession() {
        return openSession;
    }

    public List<Sale> getPendingTickets() {
        return pendingTickets;
    }
}
