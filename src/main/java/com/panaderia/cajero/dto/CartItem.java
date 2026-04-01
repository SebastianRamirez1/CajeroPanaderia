package com.panaderia.cajero.dto;

import java.io.Serializable;
import java.math.BigDecimal;

public class CartItem implements Serializable {

    private final Long productId;
    private final String sku;
    private final String name;
    private final BigDecimal price;
    private final int quantity;

    public CartItem(Long productId, String sku, String name, BigDecimal price, int quantity) {
        this.productId = productId;
        this.sku = sku;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public Long getProductId() {
        return productId;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getLineTotal() {
        return price.multiply(BigDecimal.valueOf(quantity));
    }
}
