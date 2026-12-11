package com.interview.warehouse.repository;

import com.interview.warehouse.model.Product;
import com.interview.warehouse.model.ProductId;

import java.util.List;

public interface ProductRepository {

    boolean existsProduct(ProductId productId);

    Product getProduct(ProductId productId);

    Product registerProduct(Product product);

    List<Product> getAllProducts();
}
