package com.vanthanh.orderinventory.dto;

import java.time.LocalDateTime;
import lombok.*;

// Fail format returned to Postman when can't see products, run out 
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {
    private int status;
    private String message;
    private LocalDateTime timestamp;
}