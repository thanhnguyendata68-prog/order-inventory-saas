package com.vanthanh.orderinventory.dto;

// DTO : Data Transfer Object layer is a set of intermediate classes used to receive data sent from Postman (request) and return JSON data back to Postman (response)
// Using separate DTOS instead of Entities directly offers several benefits:
// Security: It prevents the accidental exposure of sensitive fields, such as a user's pw


// Contains userId and list the product to buy 
import java.util.List;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateOrderRequest {
    private Long userId;
    private List<OrderItemRequest> items;
}