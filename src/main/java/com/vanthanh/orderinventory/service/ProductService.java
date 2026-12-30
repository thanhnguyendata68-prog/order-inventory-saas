package com.vanthanh.orderinventory.service;

// Product management & integrated inventory creation
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.vanthanh.orderinventory.dto.CreateProductRequest;
import com.vanthanh.orderinventory.dto.ProductResponse;
import com.vanthanh.orderinventory.entity.Inventory;
import com.vanthanh.orderinventory.entity.Product;
import com.vanthanh.orderinventory.exception.ResourceNotFoundException;
import com.vanthanh.orderinventory.respository.InventoryRepository;
import com.vanthanh.orderinventory.respository.ProductRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    @Transactional
    public ProductResponse createProduct(CreateProductRequest request) {
        if (request.getQuantity() < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }

        LocalDateTime now = LocalDateTime.now();

        Product product = new Product();
        product.setName(request.getName());
        product.setCategory(request.getCategory());
        product.setQuantity(request.getQuantity());
        product.setPrice(request.getPrice());
        product.setStatus(request.getStatus());
        product.setCreatedAt(now);
        product.setUpdatedAt(now);

        Product savedProduct = productRepository.save(product);

        // Automatically create a corresponding inventory record in the inventory table
        Inventory inventory = new Inventory();
        inventory.setProduct(savedProduct);
        inventory.setQuantity(savedProduct.getQuantity());
        inventory.setUpdatedAt(now);
        inventoryRepository.save(inventory);

        // This dedicated function facilitates the conversion of an Entity into a DTO, eliminating the need to repeat the `new ProductResponse(...)` code across multiple functions, while also ensuring that the API returns only the necessary JSON fields.
        return mapToResponse(savedProduct);
    }

    // `@Transactional(readOnly = true)` is used for read-only (GET) methods, preventing Hibernate from tracking object changes ("dirty checking") and thereby making queries lighter and faster.
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return mapToResponse(product);
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(String category) {
        return productRepository.findByCategory(category)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> searchProducts(String keyword) {
        return productRepository.findByNameContainingIgnoreCase(keyword)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // allow to update 
    @Transactional
    public ProductResponse updateProduct(Long id, CreateProductRequest request) {
        if (request.getQuantity() < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        LocalDateTime now = LocalDateTime.now();
        product.setName(request.getName());
        product.setCategory(request.getCategory());
        product.setQuantity(request.getQuantity());
        product.setPrice(request.getPrice());
        product.setStatus(request.getStatus());
        product.setUpdatedAt(now);

        Product updatedProduct = productRepository.save(product);

        // Resynchronized the quantities in the inventory table
        inventoryRepository.findByProductId(id).ifPresentOrElse(
                inv -> {
                    inv.setQuantity(request.getQuantity());
                    inv.setUpdatedAt(now);
                    inventoryRepository.save(inv);
                },
                () -> {
                    Inventory newInv = new Inventory();
                    newInv.setProduct(updatedProduct);
                    newInv.setQuantity(request.getQuantity());
                    newInv.setUpdatedAt(now);
                    inventoryRepository.save(newInv);
                }
        );

        return mapToResponse(updatedProduct);
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
       
        // Delete inventory records first to avoid foreign key errors in SQL Server
        inventoryRepository.findByProductId(id).ifPresent(inventoryRepository::delete);
        productRepository.delete(product);
    }

    private ProductResponse mapToResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getCategory(),
                product.getQuantity(),
                product.getPrice(),
                product.getStatus(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}