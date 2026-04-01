package com.panaderia.cajero.service;

import com.panaderia.cajero.dto.CartItem;
import com.panaderia.cajero.dto.CartView;
import com.panaderia.cajero.model.Product;
import jakarta.servlet.http.HttpSession;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class CartService {

    public static final String CART_SESSION_KEY = "cashRegisterCart";
    private static final BigDecimal TAX_RATE = new BigDecimal("0.19");

    public void addProduct(HttpSession session, Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }

        Map<Long, CartItem> cart = getMutableCart(session);
        CartItem existing = cart.get(product.getId());
        int newQuantity = quantity;

        if (existing != null) {
            newQuantity = existing.getQuantity() + quantity;
        }

        cart.put(product.getId(), new CartItem(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getPrice(),
                newQuantity
        ));
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public void removeProduct(HttpSession session, Long productId) {
        Map<Long, CartItem> cart = getMutableCart(session);
        cart.remove(productId);
        session.setAttribute(CART_SESSION_KEY, cart);
    }

    public void clear(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
    }

    public CartView getCartView(HttpSession session) {
        List<CartItem> items = new ArrayList<>(getMutableCart(session).values());
        BigDecimal subtotal = items.stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(tax).setScale(2, RoundingMode.HALF_UP);

        return new CartView(items, subtotal.setScale(2, RoundingMode.HALF_UP), tax, total);
    }

    @SuppressWarnings("unchecked")
    private Map<Long, CartItem> getMutableCart(HttpSession session) {
        Object stored = session.getAttribute(CART_SESSION_KEY);
        if (stored instanceof Map<?, ?> storedMap) {
            return (Map<Long, CartItem>) storedMap;
        }
        return new LinkedHashMap<>();
    }
}
