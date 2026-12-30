package com.vanthanh.orderinventory.dto;

// Inventory data is returned along with product names for better readability
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InventoryResponse {
    private Long id;
    private Long productId;
    private String productName;
    private int quantity;
    private LocalDateTime updatedAt;
}