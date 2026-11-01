package com.smartfood.exception;

/**
 * Exception thrown when an order does not satisfy the system's rules.
 */
public class OrderValidationException extends Exception {

    public OrderValidationException(String message) {
        super(message);
    }
}
