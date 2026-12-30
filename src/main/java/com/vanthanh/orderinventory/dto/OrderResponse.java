package com.vanthanh.orderinventory.dto;

import lombok.*;
import java.util.List;

import com.vanthanh.orderinventory.entity.OrderStatus;

import java.time.LocalDateTime;

// Order overview + list of purchased items

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    private Long id;
    private Long userId;
    private double totalAmount;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private List<OrderItemResponse> items;
}
