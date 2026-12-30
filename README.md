# Order & Inventory Management SaaS (Backend)

A production-oriented backend system for managing products, real-time stock inventory, and order processing built with **Java**, **Spring Boot**, and **SQL Server**. 

This project focuses on clean layered architecture, **database concurrency control** to prevent overselling under high load, and **deadlock prevention** for multi-item orders.

---

## Tech Stack
* **Language & Framework:** Java, Spring Boot, Spring Data JPA (Hibernate)
* **Database:** Microsoft SQL Server
* **Testing:** JUnit 5, Spring Boot Test (`@SpringBootTest`, Multithreaded Concurrency Testing)
* **Build Tool:** Maven

---

## Key Features Implemented

### 1. Core CRUD & Layered Architecture (Completed)
* Clean separation of concerns: `Controller` -> `Service` -> `Repository` -> `DTO` -> `Entity`.
* Relational database schema with 5 core tables: `users`, `products`, `inventory`, `orders`, and `order_items`.
* Centralized error handling via `GlobalExceptionHandler` with custom exceptions (`ResourceNotFoundException`, `InsufficientStockException`, `DuplicateResourceException`).
* Price snapshot at order creation time to preserve historical order totals even if product prices change later.

### 2. Concurrency Control & Anti-Overselling (Completed)
* **Pessimistic Locking (`PESSIMISTIC_WRITE`):** Applied row-level locking (`SELECT ... WITH (UPDLOCK, ROWLOCK)` in SQL Server) on inventory records during `createOrder`, `cancelOrder`, `addStock`, and `updateStock` to eliminate race conditions and lost updates.
* **Deadlock Prevention:** Automatically sorts order items by `productId` in ascending order before acquiring database locks, ensuring consistent lock acquisition order across concurrent transactions.
* **Database Indexing:** Added targeted indexes on frequently queried columns (`products.sku`, `inventory.product_id`, `orders.user_id`, `orders.status`, and composite `(user_id, status)`).

### 3. Concurrency Verification (20-Thread Integration Test)
Verified with `OrderConcurrencyTest` simulating **20 concurrent threads** purchasing the same product with an initial stock of **10** (using `ExecutorService` and `CountDownLatch`):

| Scenario | Successful Orders | Failed Orders | Remaining Stock | Result |
| :--- | :---: | :---: | :---: | :--- |
| **Without `@Lock`** (Baseline) | 20 | 0 | 8 (Corrupted) | Overselling & Lost Update |
| **With `PESSIMISTIC_WRITE`** | **10** | **10** | **0** | **100% Consistent (Passed)** |

---

## Project Roadmap
* [x] **Phase 1:** Core CRUD, Relational Schema, DTOs & Global Exception Handling
* [x] **Phase 2:** Concurrency Control (Pessimistic Locking), Deadlock Prevention, DB Indexing & 20-Thread Integration Test
* [ ] **Phase 3:** Security — Spring Security, JWT Authentication, Refresh Tokens & RBAC (`ADMIN`, `STAFF`, `CUSTOMER`)
* [ ] **Phase 4:** Comprehensive Unit/Integration Tests (>70% coverage) & Redis Caching
* [ ] **Phase 5:** Dockerization (`Dockerfile`, `docker-compose.yml`) & CI/CD Pipeline via GitHub Actions

---

## Getting Started

### Prerequisites
* Java 21 & Maven
* Microsoft SQL Server (running locally on port `1433`)

### Setup & Run
1. Clone the repository:
   ```bash
   git clone [https://github.com/thanhnguyendata68-prog/order-inventory-saas.git](https://github.com/thanhnguyendata68-prog/order-inventory-saas.git)
   cd order-inventory-saas
   ```
2. Create an empty database named `order_inventory` in SQL Server.
3. Configure your database credentials in `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:sqlserver://localhost:1433;databaseName=order_inventory;encrypt=true;trustServerCertificate=true
   spring.datasource.username=YOUR_USERNAME
   spring.datasource.password=YOUR_PASSWORD
   ```
4. Run the application:
   ```bash
   ./mvnw spring-boot:run
   ```
5. Run the concurrency test:
   ```bash
   ./mvnw test -Dtest=OrderConcurrencyTest
   ```