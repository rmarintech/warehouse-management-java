package com.interview.warehouse.model;

import java.util.Objects;
import java.util.UUID;

public record ProductId(UUID productId){

    public ProductId {
        Objects.requireNonNull(productId);
    }

    public static ProductId generateProductId(){return new ProductId(UUID.randomUUID());}
}
