package com.interview.warehouse.model;

import java.util.Objects;
import java.util.UUID;

public record OrderId(UUID orderId) {

    public OrderId{
        Objects.requireNonNull(orderId);
    }

}
