package com.interview.warehouse.repository;

import com.interview.warehouse.model.Order;
import com.interview.warehouse.model.OrderId;

import java.util.List;

public interface OrderRepository {

    boolean existOrder(OrderId orderId);

    Order getOrder(OrderId orderId);

    Order saveOrder(Order order);

    List<Order> getAllOrders();
}
