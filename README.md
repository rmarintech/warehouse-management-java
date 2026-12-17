# Warehouse Management — Core Java

A Java 21 warehouse management application focused on domain modelling, inventory consistency, order processing, sales reporting and concurrent execution, without Spring or external infrastructure.

Originally developed as a practical coding interview exercise, the project explores how to evolve a sequential in-memory application towards fine-grained concurrency control while keeping business logic readable and testable.

## Features

- **Inventory management:** register and retrieve products, increase and deduct stock, and find products below a stock threshold.
- **Order processing:** validate product existence and availability, calculate order totals, reject duplicate order identifiers and preserve inventory when stock validation fails.
- **Sales reporting:** retrieve orders, calculate total revenue and quantities sold, rank products by sales quantity, and find orders containing a product.
- **Concurrency:** coordinate order processing and stock updates using shared product-level locks, allowing operations on disjoint products to proceed independently; use concurrent repositories and volatile stock for memory visibility.
- **Testing:** JUnit 5 tests using real in-memory repositories, including concurrent order submission scenarios.

## Technology stack

| Technology | Purpose |
| --- | --- |
| Java 21 | Core language, records, collections and concurrency utilities |
| Maven | Build and dependency management |
| JUnit 5 | Automated testing |
| `BigDecimal` | Monetary calculations |
| `UUID` | Product and order identifiers |
| `ConcurrentHashMap` | Concurrent map operations and lock registry |
| `ReentrantLock` | Fine-grained, reentrant locking by product |
| `volatile` | Visibility of stock updates across threads |
| `ExecutorService`, `Callable`, `Future`, `CountDownLatch` | Concurrent test execution |

## Architecture

The application uses a layered design with domain entities, service interfaces and repository abstractions. Dependencies are injected through constructors, without a dependency injection framework.

```mermaid
flowchart TD
    R[ReportingServiceImpl] --> OS[OrderService]
    R --> PS[ProductService]
    OSI[OrderServiceImpl] -. implements .-> OS
    PSI[ProductServiceImpl] -. implements .-> PS
    OSI --> PS
    OSI --> OR[OrderRepository]
    PSI --> PR[ProductRepository]
    OSI --> PLM[ProductLockManager]
    PSI --> PLM
    IOR[InMemoryOrderRepositoryImpl] -. implements .-> OR
    IPR[InMemoryProductRepositoryImpl] -. implements .-> PR
    OSI --> D[Domain model]
    PSI --> D
```

```text
src/
├── main/java/com/interview/warehouse/
│   ├── model/
│   │   ├── Product.java
│   │   ├── ProductId.java
│   │   ├── ProductQuantity.java
│   │   ├── Order.java
│   │   └── OrderId.java
│   ├── repository/
│   │   ├── ProductRepository.java
│   │   ├── OrderRepository.java
│   │   ├── InMemoryProductRepositoryImpl.java
│   │   └── InMemoryOrderRepositoryImpl.java
│   └── service/
│       ├── ProductService.java
│       ├── ProductServiceImpl.java
│       ├── ProductLockManager.java
│       ├── OrderService.java
│       ├── OrderServiceImpl.java
│       ├── ReportingService.java
│       └── ReportingServiceImpl.java
└── test/java/com/interview/warehouse/service/
    ├── ProductServiceTest.java
    ├── OrderServiceTest.java
    └── ReportingServiceTest.java
```

## Domain modelling

- `Product` encapsulates stock modifications and rejects negative prices and stock quantities.
- `Order` is immutable and protects its order lines using `Map.copyOf()`.
- `ProductId`, `OrderId` and `ProductQuantity` are records representing domain-specific values.
- Order quantities must be strictly positive; prices and order totals may be zero.
- Stock arithmetic uses `Math.addExact()` and `Math.subtractExact()` to detect overflow.

## Concurrency strategy

A service-wide `synchronized` method is a simple way to serialize order creation, but it also blocks unrelated orders. The current design instead uses a shared `ProductLockManager` with a lock registry keyed by product identifier. The same manager is injected into `OrderServiceImpl` and `ProductServiceImpl`.

```java
private final Map<ProductId, ReentrantLock> productLocks =
        new ConcurrentHashMap<>();
```

Each order follows these steps:

1. Validate input and create an immutable snapshot of the order lines.
2. Sort product identifiers using their UUID values.
3. Acquire all required product locks in that consistent order, using `computeIfAbsent()` to share locks for the same product.
4. Check duplicate order IDs and validate stock availability.
5. Calculate the total, save the order and deduct stock.
6. Release acquired locks in reverse order in a `finally` block.

```mermaid
flowchart TD
    A[Validate input and copy order lines] --> B[Sort product IDs]
    B --> C[Acquire product locks]
    C --> D{Duplicate ID or insufficient stock?}
    D -->|Yes| E[Reject order]
    D -->|No| F[Calculate total and save order]
    F --> G[Deduct stock]
    G --> H[Return order]
    E --> I[Release locks in finally]
    H --> I
```

Consistent lock ordering prevents circular waits between product locks when all participating threads follow the same acquisition protocol. Atomic `ConcurrentHashMap.putIfAbsent()` in the order repository protects against duplicate insertion, including requests that lock different products.

### Stock updates and memory visibility

Both `increaseStockProduct()` and `releaseStockProduct()` acquire the lock for the corresponding product before reading and modifying its stock. Because the locks are reentrant, order processing can acquire multiple product locks and subsequently call `ProductServiceImpl` without blocking itself when it reacquires a lock it already holds.

Both in-memory repositories use `ConcurrentHashMap`, and registration uses atomic `putIfAbsent()` to reject duplicate identifiers. The mutable stock field in `Product` is declared `volatile` so that readers can observe updates without acquiring a lock. Volatile provides memory visibility, not atomicity for compound read-modify-write operations; those operations rely on the shared product locks.

### Example

| Order | Products | Expected locking behaviour |
| --- | --- | --- |
| A | P1, P2 | Can proceed independently of B |
| B | P3, P4 | Can proceed independently of A |
| C | P2, P3 | Must wait for overlapping locks when held |

## Testing

The test suite contains 15 JUnit 5 tests: 6 for inventory management, 4 for order processing and 5 for reporting. Tests exercise inventory operations, stock boundaries, order creation and retrieval, rejection of insufficient stock, revenue calculation, sales aggregation, rankings and order filtering. Real in-memory implementations are used to verify interactions and actual state changes without external services.

The concurrent order test submits two orders that are individually valid but jointly exceed available inventory:

| Product | Initial stock | Quantity per order | Expected remaining stock |
| --- | ---: | ---: | ---: |
| P1 | 10 | 7 | 3 |
| P2 | 20 | 12 | 8 |

The expected outcome is one successful order, one rejected order and exactly one stored order. A start latch coordinates the tasks; passing a concurrent test does not by itself prove the absence of all race conditions.

## Build and run tests

Requirements: JDK 21 and Maven.

```bash
git clone https://github.com/rmarintech/warehouse-management-java.git
cd warehouse-management-java
mvn clean test
```

Build the project:

```bash
mvn clean package
```

The project is a library-style exercise driven through service APIs and tests, rather than a standalone REST application.

## Scope and limitations

This is an educational in-memory implementation, not a production-ready transactional system.

- Product-level locking coordinates order creation and stock updates performed through services sharing the same `ProductLockManager` within a single JVM. Direct calls to public stock mutation methods on `Product` can bypass this protocol; separate JVMs do not share these locks.
- Saving an order and deducting stock are separate operations; unexpected failures do not have transactional rollback. Readers may observe an order before stock deduction finishes.
- Concurrent collections protect individual map operations, and volatile stock provides visibility of individual updates. Neither guarantees a consistent multi-product snapshot; returned product references remain mutable.
- The lock registry retains entries for product IDs encountered during processing.
- Further tests could verify duplicate concurrent requests, independent-order parallelism, concurrent stock updates, lock release after failure and broader contention scenarios.
- Reporting edge cases, including ranking ties, invalid limits and cumulative quantity overflow, can be hardened further.

For production use, database transactions, appropriate isolation or locking, idempotency and durable persistence would need to be considered.

## Author

Rubén Marín — [GitHub](https://github.com/rmarintech)
