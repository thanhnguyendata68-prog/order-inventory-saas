package com.vanthanh.orderinventory.dto;

import lombok.*;

// Details of each item in the returned order
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponse {
    private Long productId;
    private String productName;
    private int quantity;
    private double price;
}