package com.vanthanh.orderinventory;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.vanthanh.orderinventory.dto.CreateOrderRequest;
import com.vanthanh.orderinventory.dto.OrderItemRequest;
import com.vanthanh.orderinventory.entity.Inventory;
import com.vanthanh.orderinventory.entity.Product;
import com.vanthanh.orderinventory.respository.InventoryRepository;
import com.vanthanh.orderinventory.respository.ProductRepository;
import com.vanthanh.orderinventory.service.OrderService;

@SpringBootTest
class OrderConcurrencyTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Test
    void shouldPreventOversellingUnderConcurrentOrders() throws InterruptedException {
        // Ensure this userId and productId ALREADY EXIST in your SQL Server
        Long userId = 1L;
        Long productId = 1L;
        int initialStock = 10;
        int numberOfThreads = 20;

        // 1. Automatically reset stock to 10 before each test run
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new RuntimeException("Inventory not found for productId = " + productId));
        inventory.setQuantity(initialStock);
        inventory.setUpdatedAt(LocalDateTime.now());
        inventoryRepository.save(inventory);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found for productId = " + productId));
        product.setQuantity(initialStock);
        product.setUpdatedAt(LocalDateTime.now());
        productRepository.save(product);

        // 2. Prepare 20 threads to fire simultaneously
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch readyLatch = new CountDownLatch(numberOfThreads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(numberOfThreads);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);

        for (int i = 0; i < numberOfThreads; i++) {
            executor.submit(() -> {
                readyLatch.countDown();
                try {
                    startLatch.await(); // Wait until all 20 threads are ready to start at the same time
                    orderService.createOrder(buildSingleItemOrder(userId, productId, 1));
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failCount.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        readyLatch.await();
        startLatch.countDown(); // Signal all threads to start simultaneously
        doneLatch.await();
        executor.shutdown();

        // 3. Re-check the actual stock in the DB
        Inventory finalInventory = inventoryRepository.findByProductId(productId).orElseThrow();

        System.out.println("=========================================");
        System.out.println("Successful orders : " + successCount.get());
        System.out.println("Failed orders     : " + failCount.get());
        System.out.println("Remaining stock   : " + finalInventory.getQuantity());
        System.out.println("=========================================");

        assertEquals(10, successCount.get(), "There must be exactly 10 successful orders");
        assertEquals(10, failCount.get(), "There must be exactly 10 failed orders due to out of stock");
        assertEquals(0, finalInventory.getQuantity(), "Final stock must be 0");
    }

    private CreateOrderRequest buildSingleItemOrder(Long userId, Long productId, int quantity) {
        OrderItemRequest item = new OrderItemRequest();
        item.setProductId(productId);
        item.setQuantity(quantity);

        CreateOrderRequest request = new CreateOrderRequest();
        request.setUserId(userId);
        request.setItems(List.of(item));
        return request;
    }
}