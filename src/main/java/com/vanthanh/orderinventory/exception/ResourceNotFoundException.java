package com.vanthanh.orderinventory.exception;

/* The exception layer is used to define custom business-related errors for system 
 * and to centralize all error handling. This allows the app to return clean, structure JSON responses. 
 * */

// Do not see the Product/Order/User -> returned HTTP 404 NOT FOUND
public class ResourceNotFoundException extends RuntimeException{
	public ResourceNotFoundException(String message) {
        super(message);
    }
}
