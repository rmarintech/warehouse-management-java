package com.interview.warehouse.service;

import com.interview.warehouse.model.Product;
import com.interview.warehouse.model.ProductId;
import com.interview.warehouse.repository.InMemoryProductRepositoryImpl;
import com.interview.warehouse.repository.ProductRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

class ProductServiceTest {

//    Product registerProduct(Long productId, String name, BigDecimal price, Long stock);
//    Product getProduct(Long productId);
//    Product increaseStockProduct(Long productId, Long stock);
//    List<Product> getProductsWithStockBelowQuantity(Long maxQuantity);


    private ProductRepository productRepository;
    private ProductService productService ;
    private ProductLockManager productLockManager;

    @BeforeEach
    void setUp() {
        productLockManager = new ProductLockManager();
         productRepository = new InMemoryProductRepositoryImpl();
         productService = new ProductServiceImpl(productRepository, productLockManager);
    }

    @Test
    public void shouldRegisterProduct() {

        ProductId productId = new ProductId(UUID.randomUUID());
        String name = "Product 1";
        BigDecimal price = new BigDecimal("1.00");
        Long stock = 10L;

        Product product = productService.registerProduct(productId, name, price, stock);

        Assertions.assertNotNull(product);
        Assertions.assertEquals(productId, product.getProductId());
        Assertions.assertEquals(name, product.getName());
        Assertions.assertEquals(price, product.getPrice());
        Assertions.assertEquals(stock, product.getStock());
    }

    @Test
    public void shouldGetProduct() {

        ProductId productId = new ProductId(UUID.randomUUID());
        String name = "Product 1";
        BigDecimal price = new BigDecimal("1.00");
        Long stock = 10L;

        Product product = productService.registerProduct(productId, name, price, stock);

        Product productObtained = productService.getProduct(productId);

        Assertions.assertNotNull(productObtained);
        Assertions.assertEquals(productId, productObtained.getProductId());
        Assertions.assertEquals(name, productObtained.getName());
        Assertions.assertEquals(price, productObtained.getPrice());
        Assertions.assertEquals(stock, productObtained.getStock());

    }


    @Test
    public void shouldIncreaseStockProduct() {

        ProductId productId = new ProductId(UUID.randomUUID());
        String name = "Product 1";
        BigDecimal price = new BigDecimal("1.00");
        Long stock = 10L;

        Product product = productService.registerProduct(productId, name, price, stock);

        Product productIncreased = productService.increaseStockProduct(productId, 5L);
        Assertions.assertNotNull(productIncreased);
        Assertions.assertEquals(productId, productIncreased.getProductId());

        Assertions.assertEquals(name, productIncreased.getName());
        Assertions.assertEquals(price, productIncreased.getPrice());
        Assertions.assertEquals(15L, productIncreased.getStock());

    }

    @Test
    public void shouldReleaseStockProduct() {

        ProductId productId = new ProductId(UUID.randomUUID());
        String name = "Product 1";
        BigDecimal price = new BigDecimal("1.00");
        Long stock = 10L;

        Product product = productService.registerProduct(productId, name, price, stock);

        Product productReleased = productService.releaseStockProduct(productId, 5L);
        Assertions.assertNotNull(productReleased);
        Assertions.assertEquals(productId, productReleased.getProductId());

        Assertions.assertEquals(name, productReleased.getName());
        Assertions.assertEquals(price, productReleased.getPrice());
        Assertions.assertEquals(5L, productReleased.getStock());

    }

    @Test
    public void shouldNotReleaseStockProductWhenInsufficientStock() {

        ProductId productId = new ProductId(UUID.randomUUID());
        String name = "Product 1";
        BigDecimal price = new BigDecimal("1.00");
        Long stock = 4L;

        Product product = productService.registerProduct(productId, name, price, stock);

        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> productService.releaseStockProduct(productId, 5L));

        Assertions.assertEquals("Not enough stock", exception.getMessage());

        Product productReleased = productService.getProduct(productId);
        Assertions.assertNotNull(productReleased);
        Assertions.assertEquals(productId, productReleased.getProductId());

        Assertions.assertEquals(name, productReleased.getName());
        Assertions.assertEquals(price, productReleased.getPrice());
        Assertions.assertEquals(4L, productReleased.getStock());

    }

    @Test
    public void shouldGetProductsWithStockBelowQuantity() {

        ProductId productId1 = new ProductId(UUID.randomUUID());
        String name1 = "Product 1";
        BigDecimal price1 = new BigDecimal("1.00");
        Long stock1 = 10L;

        Product product1 = productService.registerProduct(productId1, name1, price1, stock1);

        ProductId productId2 = new ProductId(UUID.randomUUID());
        String name2 = "Product 2";
        BigDecimal price2 = new BigDecimal("2.00");
        Long stock2 = 20L;

        Product product2 = productService.registerProduct(productId2, name2, price2, stock2);

        ProductId productId3 = new ProductId(UUID.randomUUID());
        String name3 = "Product 3";
        BigDecimal price3 = new BigDecimal("3.00");
        Long stock3 = 15L;

        Product product3 = productService.registerProduct(productId3, name3, price3, stock3);

        List<Product> productList = productService.getProductsWithStockBelowQuantity(15L);

        Assertions.assertNotNull(productList);
        Assertions.assertEquals(productId1, productList.getFirst().getProductId());
        Assertions.assertEquals(1, productList.size());
    }
}
