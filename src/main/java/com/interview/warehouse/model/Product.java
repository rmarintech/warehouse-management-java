package com.interview.warehouse.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Product {

    private final ProductId productId;
    private final String name;
    private final BigDecimal price;
    private volatile Long stock;

    public Product(ProductId productId, String name, BigDecimal price, Long stock) {
        this.productId = Objects.requireNonNull(productId);
        this.name = Objects.requireNonNull(name);
        this.price = Objects.requireNonNull(price);
        this.stock = Objects.requireNonNull(stock);

        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        if (stock.compareTo(0L) < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }

    }

    public ProductId getProductId() {
        return productId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Long getStock() {
        return stock;
    }

    public void increaseStock(Long stock) {
        Objects.requireNonNull(stock);

        if (stock.compareTo(0L) < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
        this.stock = Math.addExact(this.stock, stock);
    }

    public void releaseStock(Long stock) {
        Objects.requireNonNull(stock);

        if (stock.compareTo(0L) < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
        long finalStock = Math.subtractExact(this.stock, stock);
        if (finalStock >= 0L) {
            this.stock = finalStock;
        } else {
            throw new IllegalArgumentException("Not enough stock");
        }

    }


}
