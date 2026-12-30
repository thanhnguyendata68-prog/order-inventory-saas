package com.vanthanh.orderinventory.service;

// View & enter/adjust inventory
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.vanthanh.orderinventory.dto.UpdateStockRequest;
import com.vanthanh.orderinventory.dto.InventoryResponse;
import com.vanthanh.orderinventory.entity.Inventory;
import com.vanthanh.orderinventory.entity.Product;
import com.vanthanh.orderinventory.exception.ResourceNotFoundException;
import com.vanthanh.orderinventory.respository.InventoryRepository;
import com.vanthanh.orderinventory.respository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final ProductRepository productRepository;

    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventories() {
        return inventoryRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    
    // @Transactional and the Rollback mechanism
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryByProductId(Long productId) {
        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product id: " + productId));
        return mapToResponse(inventory);
    }

    // Reset to the correct inventory quantity (inventory adjustment)
    @Transactional
    public InventoryResponse updateStock(Long productId, UpdateStockRequest request) {
        if (request.getQuantity() < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative");
        }

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product id: " + productId));

        LocalDateTime now = LocalDateTime.now();
        inventory.setQuantity(request.getQuantity());
        inventory.setUpdatedAt(now);

        // Synchronize quantities to the products table
        Product product = inventory.getProduct();
        product.setQuantity(request.getQuantity());
        product.setUpdatedAt(now);

        productRepository.save(product);
        Inventory saved = inventoryRepository.save(inventory);
        return mapToResponse(saved);
    }

    // Add more stock (increment the current quantity)
    @Transactional
    public InventoryResponse addStock(Long productId, UpdateStockRequest request) {
        if (request.getQuantity() <= 0) {
            throw new IllegalArgumentException("Added stock quantity must be greater than 0");
        }

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Inventory not found for product id: " + productId));

        int newQuantity = inventory.getQuantity() + request.getQuantity();
        LocalDateTime now = LocalDateTime.now();

        inventory.setQuantity(newQuantity);
        inventory.setUpdatedAt(now);

        Product product = inventory.getProduct();
        product.setQuantity(newQuantity);
        product.setUpdatedAt(now);

        productRepository.save(product);
        Inventory saved = inventoryRepository.save(inventory);
        return mapToResponse(saved);
    }

    private InventoryResponse mapToResponse(Inventory inventory) {
        return new InventoryResponse(
                inventory.getId(),
                inventory.getProduct().getId(),
                inventory.getProduct().getName(),
                inventory.getQuantity(),
                inventory.getUpdatedAt()
        );
    }
}