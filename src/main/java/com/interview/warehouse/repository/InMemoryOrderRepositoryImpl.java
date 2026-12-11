package com.interview.warehouse.repository;

import com.interview.warehouse.model.Order;
import com.interview.warehouse.model.OrderId;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryOrderRepositoryImpl implements OrderRepository {
//    private final Map<OrderId, Order> orders = new HashMap<OrderId, Order>();
    private final Map<OrderId, Order> orders = new ConcurrentHashMap<>();

    @Override
    public List<Order> getAllOrders(){
        return List.copyOf(orders.values());
    }


    @Override
    public boolean existOrder(OrderId orderId) {
        Objects.requireNonNull(orderId);
        return orders.containsKey(orderId);
    }

    @Override
    public Order getOrder(OrderId orderId) {
        Objects.requireNonNull(orderId);

        Order order = orders.get(orderId);

        if (order == null) {
            throw new IllegalArgumentException("Order Not Found");
        }

        return order;
    }

    @Override
    public Order saveOrder(Order order) {
        Objects.requireNonNull(order);

        Order orderIfAbsent = orders.putIfAbsent(order.getOrderId(), order);

        if  (orderIfAbsent != null) {
            throw new IllegalArgumentException("Order Already Exists");
        }
        return order;
    }
}
