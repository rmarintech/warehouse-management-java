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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

class ReportingServiceTest {


    private OrderService orderService;
    private ProductService productService;
    private ReportingService reportingService;

    private ProductRepository productRepository;
    private OrderRepository orderRepository;
    private ProductLockManager productLockManager;

    @BeforeEach
    public void setUp() {
        productLockManager = new ProductLockManager();
        productRepository = new InMemoryProductRepositoryImpl();
        productService = new ProductServiceImpl(productRepository, productLockManager);

        orderRepository = new InMemoryOrderRepositoryImpl();
        orderService = new OrderServiceImpl(productService, orderRepository, productLockManager);

        reportingService = new ReportingServiceImpl(orderService, productService);
    }

    private Product registerProduct(String name, BigDecimal price, Long stock){

        ProductId productId = new ProductId(UUID.randomUUID());

        return productService.registerProduct(productId, name, price, stock);
    }

    @Test
    void shouldCalculateTotalRevenueAcrossOrders() {

        OrderId orderId1 = new OrderId(UUID.randomUUID());
        OrderId orderId2 = new OrderId(UUID.randomUUID());

        Product product1 = registerProduct("product1", BigDecimal.TWO, 10L);
        Product product2 = registerProduct("product2", BigDecimal.TEN, 30L);

        Map<ProductId, ProductQuantity> orderLines1 = new HashMap<ProductId, ProductQuantity>();
        orderLines1.put(product1.getProductId(), new ProductQuantity(4L)); // 02 * 04 = 08
        orderLines1.put(product2.getProductId(), new ProductQuantity(3L)); // 10 * 03 = 30

        Map<ProductId, ProductQuantity> orderLines2 = new HashMap<ProductId, ProductQuantity>();
        orderLines2.put(product1.getProductId(), new ProductQuantity(5L)); // 02 * 05 = 10
        orderLines2.put(product2.getProductId(), new ProductQuantity(6L)); // 10 * 06 = 60

        Order order1 = orderService.createOrder(orderId1, orderLines1);
        Order order2 = orderService.createOrder(orderId2, orderLines2);

        BigDecimal totalRevenue = reportingService.getTotalRevenue();

        Assertions.assertEquals(new BigDecimal("38"), order1.getTotalAmount());
        Assertions.assertEquals(new BigDecimal("70"), order2.getTotalAmount());

        Assertions.assertEquals(new BigDecimal("108"), totalRevenue);


    }

    @Test
    void shouldGetAllOrders(){
        OrderId orderId1 = new OrderId(UUID.randomUUID());
        OrderId orderId2 = new OrderId(UUID.randomUUID());

        Product product1 = registerProduct("product1", BigDecimal.TWO, 10L);
        Product product2 = registerProduct("product2", BigDecimal.TEN, 30L);

        Map<ProductId, ProductQuantity> orderLines1 = new HashMap<ProductId, ProductQuantity>();
        orderLines1.put(product1.getProductId(), new ProductQuantity(4L)); // 02 * 04 = 08
        orderLines1.put(product2.getProductId(), new ProductQuantity(3L)); // 10 * 03 = 30

        Map<ProductId, ProductQuantity> orderLines2 = new HashMap<ProductId, ProductQuantity>();
        orderLines2.put(product1.getProductId(), new ProductQuantity(5L)); // 02 * 04 = 08
        orderLines2.put(product2.getProductId(), new ProductQuantity(6L)); // 10 * 03 = 30

        Order order1 = orderService.createOrder(orderId1, orderLines1);
        Order order2 = orderService.createOrder(orderId2, orderLines2);

        List<Order> orders = reportingService.getAllOrders();

        Assertions.assertEquals(2, orders.size());
    }

    @Test
    void shouldGetTotalQuantityOfProductSold(){

        OrderId orderId1 = new OrderId(UUID.randomUUID());
        OrderId orderId2 = new OrderId(UUID.randomUUID());

        Product product1 = registerProduct("product1", BigDecimal.TWO, 10L);
        Product product2 = registerProduct("product2", BigDecimal.TEN, 30L);

        Map<ProductId, ProductQuantity> orderLines1 = new HashMap<ProductId, ProductQuantity>();
        orderLines1.put(product1.getProductId(), new ProductQuantity(4L)); // 02 * 04 = 08
        orderLines1.put(product2.getProductId(), new ProductQuantity(3L)); // 10 * 03 = 30

        Map<ProductId, ProductQuantity> orderLines2 = new HashMap<ProductId, ProductQuantity>();
        orderLines2.put(product1.getProductId(), new ProductQuantity(5L)); // 02 * 04 = 08
        orderLines2.put(product2.getProductId(), new ProductQuantity(6L)); // 10 * 03 = 30

        Order order1 = orderService.createOrder(orderId1, orderLines1);
        Order order2 = orderService.createOrder(orderId2, orderLines2);

        Long p1QuantitySold = reportingService.totalQuantitySoldOfProduct(product1.getProductId());

        Assertions.assertEquals(9L, p1QuantitySold);

    }

    @Test
    void shouldGetTopNSellingProductsByQuantity(){


        OrderId orderId1 = new OrderId(UUID.randomUUID());
        OrderId orderId2 = new OrderId(UUID.randomUUID());

        Product product1 = registerProduct("product1", new BigDecimal("10"), 10L);
        Product product2 = registerProduct("product2", new BigDecimal("20"), 20L);
        Product product3 = registerProduct("product3", new BigDecimal("30"), 30L);
        Product product4 = registerProduct("product4", new BigDecimal("40"), 40L);

        Map<ProductId, ProductQuantity> orderLines1 = new HashMap<ProductId, ProductQuantity>();
        orderLines1.put(product1.getProductId(), new ProductQuantity(1L));
        orderLines1.put(product2.getProductId(), new ProductQuantity(2L));

        Map<ProductId, ProductQuantity> orderLines2 = new HashMap<ProductId, ProductQuantity>();
        orderLines2.put(product3.getProductId(), new ProductQuantity(3L));
        orderLines2.put(product4.getProductId(), new ProductQuantity(4L));

        Order order1 = orderService.createOrder(orderId1, orderLines1);
        Order order2 = orderService.createOrder(orderId2, orderLines2);

        List<Product> rankingList = reportingService.getTopNSellingProductsByQuantity(4);

        Assertions.assertEquals(4, rankingList.size());
        Assertions.assertEquals(product4.getProductId(), rankingList.get(0).getProductId());
        Assertions.assertEquals(product3.getProductId(), rankingList.get(1).getProductId());
        Assertions.assertEquals(product2.getProductId(), rankingList.get(2).getProductId());
        Assertions.assertEquals(product1.getProductId(), rankingList.get(3).getProductId());
    }



    @Test
    void shouldGetAllOrdersByProductId(){


        OrderId orderId1 = new OrderId(UUID.randomUUID());
        OrderId orderId2 = new OrderId(UUID.randomUUID());

        Product product1 = registerProduct("product1", new BigDecimal("10"), 10L);
        Product product2 = registerProduct("product2", new BigDecimal("20"), 20L);
        Product product3 = registerProduct("product3", new BigDecimal("30"), 30L);
        Product product4 = registerProduct("product4", new BigDecimal("40"), 40L);

        Map<ProductId, ProductQuantity> orderLines1 = new HashMap<ProductId, ProductQuantity>();
        orderLines1.put(product1.getProductId(), new ProductQuantity(1L));
        orderLines1.put(product2.getProductId(), new ProductQuantity(2L));

        Map<ProductId, ProductQuantity> orderLines2 = new HashMap<ProductId, ProductQuantity>();
        orderLines2.put(product3.getProductId(), new ProductQuantity(3L));
        orderLines2.put(product4.getProductId(), new ProductQuantity(4L));

        Order order1 = orderService.createOrder(orderId1, orderLines1);
        Order order2 = orderService.createOrder(orderId2, orderLines2);

        List<Order> ordersContainingProduct = reportingService.getAllOrdersByProductId(product3.getProductId());

        Assertions.assertEquals(1, ordersContainingProduct.size());
        Assertions.assertEquals(ordersContainingProduct.getFirst().getOrderId(), order2.getOrderId());




    }
//    List<Order> getAllOrders();
//    BigDecimal getTotalRevenue();
//    Long totalQuantitySoldOfProduct(ProductId productId);

}
