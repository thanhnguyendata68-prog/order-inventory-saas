package com.vanthanh.orderinventory.dto;

// Use to adjust the stock
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStockRequest {
    private int quantity;
}
