package com.vanthanh.orderinventory.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductRequest {
    private String name;
    private String category;
    private int quantity;
    private double price;
    private String status;
}
