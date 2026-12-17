package com.interview.warehouse.service;

import com.interview.warehouse.model.*;
import com.interview.warehouse.repository.OrderRepository;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final ProductLockManager productLockManager;


    public OrderServiceImpl(ProductService productService, OrderRepository orderRepository, ProductLockManager productLockManager) {
        this.productService = Objects.requireNonNull(productService);
        this.orderRepository = Objects.requireNonNull(orderRepository);
        this.productLockManager = Objects.requireNonNull(productLockManager);
    }

    @Override
    public List<Order> getAllOrders() {
        return orderRepository.getAllOrders();
    }

    @Override
    public Order getOrder(OrderId orderId) {
        Objects.requireNonNull(orderId);
        return orderRepository.getOrder(orderId);
    }

    @Override
    public boolean existOrder(OrderId orderId) {
        Objects.requireNonNull(orderId);
        return orderRepository.existOrder(orderId);
    }

    @Override
    //public synchronized Order createOrder(OrderId orderId, Map<ProductId, ProductQuantity> orderLines) {
    public  Order createOrder(OrderId orderId, Map<ProductId, ProductQuantity> orderLines) {
        Objects.requireNonNull(orderId);
        Objects.requireNonNull(orderLines);

        if (orderLines.isEmpty()) {
            throw new IllegalArgumentException("orderLines must not be empty");
        }

        Map<ProductId, ProductQuantity> validatedOrderLines = Map.copyOf(orderLines);

        List<ProductId> sortedIds = new ArrayList<>(validatedOrderLines.keySet());
        sortedIds.sort(Comparator.comparing(id -> id.productId()));

        List<ReentrantLock> acquiredLocks = new ArrayList<>();
        try {
            for (ProductId productId : sortedIds){

                ReentrantLock lock = productLockManager.getLock(productId);
                lock.lock();
                acquiredLocks.add(lock);
            }

            if (existOrder(orderId)) {
                throw new IllegalArgumentException("OrderId Already Exists: " + orderId);
            }

            return createOrderAfterLockingProductId(orderId, validatedOrderLines);

        } finally {
            for (ReentrantLock lock : acquiredLocks.reversed()) {
                lock.unlock();
            }
        }
    }


    private Order createOrderAfterLockingProductId (OrderId orderId, Map<ProductId, ProductQuantity> validatedOrderLines){
        if (!checkIfThereIsEnoughStockOfAllProducts(validatedOrderLines)) {
            throw new IllegalArgumentException("Not Enough Stock");
        }

        BigDecimal totalAmount = calculateTotalAmount(validatedOrderLines);
        Order order = orderRepository.saveOrder(new Order(orderId, validatedOrderLines, totalAmount));
        releaseStocks(validatedOrderLines);

        return order;
    }

    private void releaseStocks(Map<ProductId, ProductQuantity> orderLines) {
        for (Map.Entry<ProductId, ProductQuantity> entry : orderLines.entrySet()) {
            ProductId productId = entry.getKey();
            ProductQuantity productQuantity = entry.getValue();
            productService.releaseStockProduct(productId, productQuantity.productQuantity());
        }
    }

    private BigDecimal calculateTotalAmount(Map<ProductId, ProductQuantity> orderLines) {

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Map.Entry<ProductId, ProductQuantity> entry : orderLines.entrySet()) {
            ProductId productId = entry.getKey();
            ProductQuantity productQuantity = entry.getValue();
            Product product = productService.getProduct(productId);

            BigDecimal quantity = BigDecimal.valueOf(productQuantity.productQuantity());

            totalAmount = totalAmount.add(product.getPrice().multiply(quantity));
        }
        return totalAmount;
    }

    private boolean checkIfThereIsEnoughStockOfAllProducts(Map<ProductId, ProductQuantity> orderLine) {
        boolean thereIsEnoughStockOfAllProducts = true;
        for (Map.Entry<ProductId, ProductQuantity> entry : orderLine.entrySet()) {

            Product product = productService.getProduct(entry.getKey());
            ProductQuantity productQuantity = entry.getValue();

            if (productQuantity.productQuantity() > product.getStock()) {
                thereIsEnoughStockOfAllProducts = false;
                break;
            }
        }
        return thereIsEnoughStockOfAllProducts;
    }

}
