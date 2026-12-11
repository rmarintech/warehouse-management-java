package com.interview.warehouse.service;

import com.interview.warehouse.model.Product;
import com.interview.warehouse.model.ProductId;
import com.interview.warehouse.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.*;


public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = Objects.requireNonNull(productRepository);
    }

    @Override
    public Product registerProduct(ProductId productId, String name, BigDecimal price, Long stock) {

        Product product = new Product(productId, name, price, stock);
        return productRepository.registerProduct(product);

    }

    @Override
    public Product getProduct(ProductId productId) {
        Objects.requireNonNull(productId);
        return productRepository.getProduct(productId);
    }

    @Override
    public Product increaseStockProduct(ProductId productId, Long stock) {
        Product product = getProduct(productId);
        product.increaseStock(stock);
        return product;
    }

    @Override
    public Product releaseStockProduct(ProductId productId, Long stock) {

        Product product = getProduct(productId);
        product.releaseStock(stock);
        return product;
    }

    @Override
    public List<Product> getProductsWithStockBelowQuantity(Long maxQuantity) {
        Objects.requireNonNull(maxQuantity);

        List<Product> productsWithStockBelowQuantity = new ArrayList<>();
        List<Product> productList = productRepository.getAllProducts();

        for (Product product : productList) {
            if (product.getStock().compareTo(maxQuantity) < 0) {
                productsWithStockBelowQuantity.add(product);
            }
        }

        return productsWithStockBelowQuantity;
    }
}
