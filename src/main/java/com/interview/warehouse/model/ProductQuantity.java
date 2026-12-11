package com.interview.warehouse.model;

import java.util.Objects;

public record ProductQuantity(Long productQuantity) {

    public ProductQuantity {
        Objects.requireNonNull(productQuantity);
        if (productQuantity < 1L) {
            throw new IllegalArgumentException("productQuantity must be greater than 1" );
        }
    }
}
