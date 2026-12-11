package com.interview.warehouse.service;

import com.interview.warehouse.model.Order;
import com.interview.warehouse.model.Product;
import com.interview.warehouse.model.ProductId;
import com.interview.warehouse.model.ProductQuantity;

import java.math.BigDecimal;
import java.util.*;

public class ReportingServiceImpl implements ReportingService {

    /**
     * system must support:
     * - Retrieving all successfully processed orders.
     * - Calculating total revenue across all orders.
     * - Calculating the total quantity sold for a specific product.
     * - Retrieving the top N best-selling products by quantity sold.
     * - Retrieving all orders containing a specific product.
     */

    private final OrderService orderService;
    private final ProductService productService;

    public ReportingServiceImpl(OrderService orderService, ProductService productService) {
        this.orderService = orderService;
        this.productService = productService;
    }

    @Override
    public List<Order> getAllOrders() {
        return orderService.getAllOrders();
    }

    @Override
    public BigDecimal getTotalRevenue() {
        BigDecimal totalRevenue = BigDecimal.ZERO;

        List<Order> orders = getAllOrders();
        for (Order order : orders) {
            totalRevenue = totalRevenue.add(order.getTotalAmount());
        }

        return totalRevenue;

    }

    @Override
    public Long totalQuantitySoldOfProduct(ProductId productId) {

        Objects.requireNonNull(productId);
        long totalQuantitySold = 0L;
        List<Order> orders = getAllOrders();
        for (Order order : orders) {

            ProductQuantity quantity = order.getOrderLines().get(productId);

            if (quantity != null) {
                totalQuantitySold = Math.addExact(totalQuantitySold, quantity.productQuantity());
            }
        }
        return totalQuantitySold;
    }


    @Override
    public List<Product> getTopNSellingProductsByQuantity(int topN) {

        List<Product> topNList = new ArrayList<>();

        Map<ProductId, ProductQuantity> totalSells = new HashMap<>();

        List<Order> orders = getAllOrders();
        for (Order order : orders) {
            Map<ProductId, ProductQuantity> orderLines = order.getOrderLines();
            for (Map.Entry<ProductId, ProductQuantity> orderLine : orderLines.entrySet()) {

                if (null == totalSells.get(orderLine.getKey())) {
                    totalSells.put(orderLine.getKey(), orderLine.getValue());
                } else {
                    Long actualQuantity = totalSells.get(orderLine.getKey()).productQuantity();
                    Long expectedQuantity = actualQuantity + orderLine.getValue().productQuantity();
                    totalSells.replace(orderLine.getKey(), new ProductQuantity(expectedQuantity));
                }
            }
        }

        List<Map.Entry<ProductId, ProductQuantity>> ranking = new ArrayList<>(totalSells.entrySet());

//        ranking.sort(
//                (entry1, entry2)
//                        ->
//                        Long.compare(entry2.getValue().productQuantity(), entry1.getValue().productQuantity()
//                        )
//        );

        ranking.sort(Comparator.comparingLong((Map.Entry<ProductId, ProductQuantity> entry )-> entry.getValue().productQuantity()).reversed());

        for (int i = 0; i < topN && i < ranking.size(); i++) {
            Product p = productService.getProduct(ranking.get(i).getKey());
            topNList.add(p);
        }

        return topNList;

    }

    @Override
    public List<Order> getAllOrdersByProductId(ProductId productId) {
        Objects.requireNonNull(productId);
        List<Order> orderListToReturn = new ArrayList<>();
        List<Order> orders = getAllOrders();
        for (Order order : orders) {
            if (null != order.getOrderLines().get(productId)) {
                orderListToReturn.add(order);
            }
        }
        return orderListToReturn;

    }

}
