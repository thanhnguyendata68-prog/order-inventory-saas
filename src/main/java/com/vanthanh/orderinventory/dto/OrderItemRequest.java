package com.vanthanh.orderinventory.dto;

// Contain productId and quantity
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemRequest {
    private Long productId;
    private int quantity;
}