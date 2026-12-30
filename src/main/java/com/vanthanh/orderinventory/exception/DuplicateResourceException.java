package com.vanthanh.orderinventory.exception;

// Used when duplicated email, or SKU products -> returned HTP 409 Conflict
public class DuplicateResourceException extends RuntimeException {
	public DuplicateResourceException(String message) {
        super(message);
    }
}
