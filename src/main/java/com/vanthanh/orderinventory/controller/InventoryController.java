package com.vanthanh.orderinventory.controller;

// View inventory, perform inventory adjustments, and add new stock
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.vanthanh.orderinventory.dto.UpdateStockRequest;
import com.vanthanh.orderinventory.dto.InventoryResponse;
import com.vanthanh.orderinventory.service.InventoryService;
import lombok.RequiredArgsConstructor;


// @RestController: Marks this as a REST API Controller — any data returned will be automatically converted to JSON by Spring (instead of looking for an HTML file).
// @RequestMapping("/api/..."): Sets a common path prefix for all APIs within that class.
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public ResponseEntity<List<InventoryResponse>> getAllInventories() {
        return ResponseEntity.ok(inventoryService.getAllInventories());
    }

    @GetMapping("/{productId}")
    public ResponseEntity<InventoryResponse> getInventoryByProductId(
            @PathVariable("productId") Long productId) {
        return ResponseEntity.ok(inventoryService.getInventoryByProductId(productId));
    }

    // @RequestBody: Takes the JSON string you send via the Body → raw → JSON tab in Postman and automatically maps it to a DTO (e.g., CreateProductRequest, CreateOrderRequest, etc.).
    // Overwrite with the accurate inventory quantity (stocktake)
    @PutMapping("/{productId}")
    public ResponseEntity<InventoryResponse> updateStock(
            @PathVariable("productId") Long productId,
            @RequestBody UpdateStockRequest request) {
        return ResponseEntity.ok(inventoryService.updateStock(productId, request));
    }

    // @PathVariable("id"): Retrieves a value directly from the URL path (e.g., /api/products/1 → id = 1). Specifying the name "id" explicitly helps prevent errors related to missing parameter names when running the application in Eclipse.
    // Add more stock (accumulate into current inventory)
    @PatchMapping("/{productId}/add")
    public ResponseEntity<InventoryResponse> addStock(
            @PathVariable("productId") Long productId,
            @RequestBody UpdateStockRequest request) {
        return ResponseEntity.ok(inventoryService.addStock(productId, request));
    }
}