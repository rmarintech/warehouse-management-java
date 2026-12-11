package com.interview.warehouse.model;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Objects;

public final class Order {

    private final OrderId orderId;
    private final Map<ProductId, ProductQuantity> orderLines;
    private final BigDecimal totalAmount;

    public Order(OrderId orderId, Map<ProductId, ProductQuantity> orderLines, BigDecimal totalAmount) {
        this.orderId = Objects.requireNonNull(orderId);
        this.orderLines = Map.copyOf(orderLines);
        this.totalAmount = Objects.requireNonNull(totalAmount);

        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Total amount cannot be negative");
        }

        if (this.orderLines.isEmpty()) {
            throw new IllegalArgumentException("Order lines cannot be empty");
        }
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public OrderId getOrderId() {
        return orderId;
    }

    public Map<ProductId, ProductQuantity> getOrderLines() {
        return orderLines;
    }
}
