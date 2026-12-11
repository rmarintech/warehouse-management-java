package com.interview.warehouse.repository;

import com.interview.warehouse.model.Product;
import com.interview.warehouse.model.ProductId;

import java.util.*;

public class InMemoryProductRepositoryImpl implements ProductRepository {

    private final Map<ProductId, Product> products = new HashMap<>();

    @Override
    public boolean existsProduct(ProductId productId) {
        return products.containsKey(productId);
    }

    @Override
    public Product getProduct(ProductId productId) {
        Product product = products.get(productId);

        if (product == null) {
            throw new IllegalArgumentException("Product does not exist");
        }

        return product;
    }

    @Override
    public Product registerProduct(Product product) {
        Objects.requireNonNull(product);

        Product existingProduct = products.putIfAbsent(product.getProductId(), product);
        if (existingProduct != null) {
            throw new IllegalArgumentException("Product already exist");
        }
        return product;
    }

    @Override
    public List<Product> getAllProducts() {
        return List.copyOf(products.values());
    }
}
