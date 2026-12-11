package com.interview.warehouse.service;

import com.interview.warehouse.model.Order;
import com.interview.warehouse.model.OrderId;
import com.interview.warehouse.model.ProductId;
import com.interview.warehouse.model.ProductQuantity;

import java.util.List;
import java.util.Map;

public interface OrderService {

    Order getOrder(OrderId orderId);

    boolean existOrder(OrderId orderId);

    Order createOrder(OrderId orderId, Map<ProductId, ProductQuantity> orderLines);

    List<Order> getAllOrders();


}
