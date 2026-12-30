package com.vanthanh.orderinventory.service;

// Create, reserve, confirm, and cancel orders
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.vanthanh.orderinventory.dto.CreateOrderRequest;
import com.vanthanh.orderinventory.dto.OrderItemRequest;
import com.vanthanh.orderinventory.dto.OrderItemResponse;
import com.vanthanh.orderinventory.dto.OrderResponse;
import com.vanthanh.orderinventory.entity.Inventory;
import com.vanthanh.orderinventory.entity.Order;
import com.vanthanh.orderinventory.entity.OrderItem;
import com.vanthanh.orderinventory.entity.Product;
import com.vanthanh.orderinventory.entity.User;
import com.vanthanh.orderinventory.entity.OrderStatus;
import com.vanthanh.orderinventory.exception.InsufficientStockException;
import com.vanthanh.orderinventory.exception.ResourceNotFoundException;
import com.vanthanh.orderinventory.respository.InventoryRepository;
import com.vanthanh.orderinventory.respository.OrderRepository;
import com.vanthanh.orderinventory.respository.ProductRepository;
import com.vanthanh.orderinventory.respository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + request.getUserId()));

     // CHANGE 1: Sort the list of items by productId in ascending order to prevent deadlocks
        List<OrderItemRequest> sortedItems = request.getItems().stream()
                .sorted(Comparator.comparing(OrderItemRequest::getProductId))
                .toList();
        
        LocalDateTime now = LocalDateTime.now();

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        List<OrderItem> orderItems = new ArrayList<>();
        double totalAmount = 0.0;

     // 2. Iterate through each item, lock the corresponding Inventory row, and deduct from stock
        for (OrderItemRequest itemReq : sortedItems) {
            if (itemReq.getQuantity() <= 0) {
                throw new IllegalArgumentException("Item quantity must be greater than 0");
            }

         // CHANGE 2: Use findByProductId to lock the Inventory row before subtracting from the warehouse
            Inventory inventory = inventoryRepository.findByProductIdForUpdate(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Inventory not found for product id: " + itemReq.getProductId()));

            Product product = productRepository.findById(itemReq.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with id: " + itemReq.getProductId()));
            
            // Check enough products in stock or not
            if (inventory.getQuantity() < itemReq.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for product '" + product.getName()
                        + "'. Available: " + inventory.getQuantity()
                        + ", requested: " + itemReq.getQuantity());
            }

            // Deduct from inventory and synchronize with the products table
            int remaining = inventory.getQuantity() - itemReq.getQuantity();
            inventory.setQuantity(remaining);
            inventory.setUpdatedAt(now);
            inventoryRepository.save(inventory);

            product.setQuantity(remaining);
            product.setUpdatedAt(now);
            productRepository.save(product);

            // Capture the price at the time of purchase
            // If you update a product's price in the `products` table next month, the total amount and unit price for existing orders in `order_items` will remain unchanged, reflecting the prices at the time the customers placed their orders.
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(itemReq.getQuantity());
            orderItem.setPrice(product.getPrice());
            orderItems.add(orderItem);

            totalAmount += product.getPrice() * itemReq.getQuantity();
        }

        order.setItems(orderItems);
        order.setTotalAmount(totalAmount);

        // CascadeType.ALL will automatically save the rows in order_items as well
        Order savedOrder = orderRepository.save(order);
        return mapToResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));
        return mapToResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
        return orderRepository.findByUserId(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public OrderResponse confirmOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Only PENDING orders can be confirmed");
        }

        order.setStatus(OrderStatus.CONFIRMED);
        order.setUpdatedAt(LocalDateTime.now());
        return mapToResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Order is already cancelled");
        }

        // Sort items by productId in ascending order before requesting inventory lock.
        List<OrderItem> sortedItems = order.getItems().stream()
                .sorted(Comparator.comparing(item -> item.getProduct().getId()))
                .toList();
        
        LocalDateTime now = LocalDateTime.now();

        // Refund the remaining stock for each item in the order
        for (OrderItem item : sortedItems) {
            Product product = item.getProduct();
            Inventory inventory = inventoryRepository.findByProductIdForUpdate(product.getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Inventory not found for product id: " + product.getId()));

            int restored = inventory.getQuantity() + item.getQuantity();
            inventory.setQuantity(restored);
            inventory.setUpdatedAt(now);
            inventoryRepository.save(inventory);

            product.setQuantity(restored);
            product.setUpdatedAt(now);
            productRepository.save(product);
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setUpdatedAt(now);
        return mapToResponse(orderRepository.save(order));
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getPrice()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                itemResponses
        );
    }
}
