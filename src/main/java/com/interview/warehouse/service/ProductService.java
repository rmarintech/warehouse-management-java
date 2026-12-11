package com.interview.warehouse.service;

import com.interview.warehouse.model.Product;
import com.interview.warehouse.model.ProductId;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {

    Product registerProduct(ProductId productId, String name, BigDecimal price, Long stock);

    Product getProduct(ProductId productId);

    Product increaseStockProduct(ProductId productId, Long stock);

    Product releaseStockProduct(ProductId productId, Long stock);

    List<Product> getProductsWithStockBelowQuantity(Long maxQuantity);

}

