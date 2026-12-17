package com.interview.warehouse.service;

import com.interview.warehouse.model.ProductId;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class ProductLockManager {

    private final Map<ProductId, ReentrantLock> productLocks = new ConcurrentHashMap<>();

    public ReentrantLock getLock(ProductId productId) {
        return productLocks.computeIfAbsent(productId, id -> new ReentrantLock());
    }
}
