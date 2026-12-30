package com.vanthanh.orderinventory.exception;


// When ordered more than what we have in stock -> returned HTTP 400 Bad Request
public class InsufficientStockException extends RuntimeException {
	public InsufficientStockException(String message) {
        super(message);
    }
}
