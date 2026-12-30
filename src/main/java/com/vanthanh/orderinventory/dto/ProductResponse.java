package com.vanthanh.orderinventory.dto;

// Product data returned to Postman

import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private Long id;
    private String name;
    private String category;
    private int quantity;
    private double price;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}