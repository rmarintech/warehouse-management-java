package com.interview.warehouse.service;

import com.interview.warehouse.model.*;
import com.interview.warehouse.repository.InMemoryOrderRepositoryImpl;
import com.interview.warehouse.repository.InMemoryProductRepositoryImpl;
import com.interview.warehouse.repository.OrderRepository;
import com.interview.warehouse.repository.ProductRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;

class OrderServiceTest {

    private OrderService orderService;
    private OrderRepository orderRepository;
    private ProductService productService;
    private ProductRepository productRepository;
    private ProductLockManager productLockManager;

    @BeforeEach
    void setUp() {
        productLockManager = new ProductLockManager();
        productRepository = new InMemoryProductRepositoryImpl();
        productService = new ProductServiceImpl(productRepository, productLockManager);
        orderRepository = new InMemoryOrderRepositoryImpl();
        orderService = new OrderServiceImpl(productService, orderRepository, productLockManager);
    }

    private Product registerProduct(String name, BigDecimal price, Long stock) {
        ProductId productId = new ProductId(UUID.randomUUID());
        return productService.registerProduct(productId, name, price, stock);
    }

    @Test
    void shouldGetOrderById() {

        OrderId orderId = new OrderId(UUID.randomUUID());
        String name = "product1";
        BigDecimal price = BigDecimal.TWO;
        Long stock = 10L;

        Product product = registerProduct(name, price, stock);

        Map<ProductId, ProductQuantity> orderLines = Map.of(product.getProductId(), new ProductQuantity(10L));

        orderService.createOrder(orderId, orderLines);

        Order order = orderService.getOrder(orderId);

        Assertions.assertNotNull(order);
        Assertions.assertNotNull(order.getOrderLines());

        Assertions.assertEquals(orderId, order.getOrderId());
        Assertions.assertEquals(orderLines, order.getOrderLines());
        Assertions.assertEquals(new BigDecimal("20"), order.getTotalAmount());

    }

    @Test
    void shouldCreateOrder() {

        OrderId orderId = new OrderId(UUID.randomUUID());
        String name1 = "product1";
        BigDecimal price1 = BigDecimal.TWO;
        Long stock1 = 8L;

        String name2 = "product2";
        BigDecimal price2 = BigDecimal.TEN;
        Long stock2 = 3L;

        Product product1 = registerProduct(name1, price1, stock1);
        Product product2 = registerProduct(name2, price2, stock2);

        Map<ProductId, ProductQuantity> orderLines = new HashMap<ProductId, ProductQuantity>();
        orderLines.put(product1.getProductId(), new ProductQuantity(4L)); // 02 * 04 = 08 || 08 - 04 = 04
        orderLines.put(product2.getProductId(), new ProductQuantity(3L)); // 10 * 03 = 30 || 03 - 03 = 00

        Order order = orderService.createOrder(orderId, orderLines);

        Assertions.assertNotNull(order);
        Assertions.assertNotNull(order.getOrderLines());

        Assertions.assertEquals(orderId, order.getOrderId());
        Assertions.assertEquals(orderLines, order.getOrderLines());
        Assertions.assertEquals(new BigDecimal("38"), order.getTotalAmount());

        Assertions.assertEquals(4L, product1.getStock());
        Assertions.assertEquals(0L, product2.getStock());

    }

    @Test
    void shouldRejectOrderWithInsufficientStock() {

        OrderId orderId = new OrderId(UUID.randomUUID());
        String name1 = "product1";
        BigDecimal price1 = BigDecimal.TWO;
        Long stock1 = 1L;

        String name2 = "product2";
        BigDecimal price2 = BigDecimal.TEN;
        Long stock2 = 3L;

        Product product1 = registerProduct(name1, price1, stock1);
        Product product2 = registerProduct(name2, price2, stock2);

        Map<ProductId, ProductQuantity> orderLines = new HashMap<ProductId, ProductQuantity>();
        orderLines.put(product1.getProductId(), new ProductQuantity(4L)); // 02 * 04 = 08 || 01 - 04 = Error
        orderLines.put(product2.getProductId(), new ProductQuantity(3L)); // 10 * 03 = 30 || 03 - 03 = 00

        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> orderService.createOrder(orderId, orderLines)
        );

        Assertions.assertEquals("Not Enough Stock", exception.getMessage());

        Assertions.assertEquals(1L, product1.getStock());
        Assertions.assertEquals(3L, product2.getStock());

        Assertions.assertFalse(orderService.existOrder(orderId));

    }

    @Test
    void onlyOneConcurrentOrderShouldProceed() {

        OrderId orderId1 = new OrderId(UUID.randomUUID());
        OrderId orderId2 = new OrderId(UUID.randomUUID());

        Product product1 = registerProduct("product1", new BigDecimal("10"), 10L);
        Product product2 = registerProduct("product2", new BigDecimal("20"), 20L);

        Map<ProductId, ProductQuantity> orderLines1 = new HashMap<ProductId, ProductQuantity>();
        orderLines1.put(product1.getProductId(), new ProductQuantity(7L));
        orderLines1.put(product2.getProductId(), new ProductQuantity(12L));

        Map<ProductId, ProductQuantity> orderLines2 = new HashMap<ProductId, ProductQuantity>();
        orderLines2.put(product1.getProductId(), new ProductQuantity(7L));
        orderLines2.put(product2.getProductId(), new ProductQuantity(12L));

        List<Order> createdOrderList = new ArrayList<>();

        try (ExecutorService executorService = Executors.newFixedThreadPool(2)) {
            CountDownLatch startLatch = new CountDownLatch(1);

            Callable<Order> task1 = () -> {
                startLatch.await();
                return orderService.createOrder(orderId1, orderLines1);
            };

            Callable<Order> task2 = () -> {
                startLatch.await();
                return orderService.createOrder(orderId2, orderLines2);
            };

            Future<Order> future1 = executorService.submit(task1);
            Future<Order> future2 = executorService.submit(task2);
            startLatch.countDown();

            for (Future<Order> future : List.of(future1, future2)) {
                try {
                    createdOrderList.add(future.get(10, TimeUnit.SECONDS));
                } catch (ExecutionException exception) {
                    Assertions.assertInstanceOf(IllegalArgumentException.class, exception.getCause());
                    Assertions.assertEquals("Not Enough Stock", exception.getCause().getMessage());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    Assertions.fail(exception);
                } catch (TimeoutException exception) {
                    Assertions.fail(exception);
                }
            }

        }

        Assertions.assertEquals(1L, createdOrderList.size());
        Assertions.assertEquals(1L, orderService.getAllOrders().size());
        Assertions.assertEquals(3L, product1.getStock());
        Assertions.assertEquals(8L, product2.getStock());

    }

//    Order getOrder(OrderId orderId);
//    boolean existOrder(OrderId orderId);
//    Order createOrder(OrderId orderId, Map<ProductId, ProductQuantity> orderLines);

}
