package com.interview.warehouse.service;

import com.interview.warehouse.model.Order;
import com.interview.warehouse.model.Product;
import com.interview.warehouse.model.ProductId;

import java.math.BigDecimal;
import java.util.List;

public interface ReportingService {


    List<Order> getAllOrders();

    BigDecimal getTotalRevenue();

    Long totalQuantitySoldOfProduct(ProductId productId);

    List<Product> getTopNSellingProductsByQuantity(int topN);

    List<Order> getAllOrdersByProductId(ProductId productId);

}
