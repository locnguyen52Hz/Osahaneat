package com.example.restaurant.management.Excetion;

import org.springframework.http.HttpStatus;

public class InvalidOrderTransitionException extends RuntimeException {

    public InvalidOrderTransitionException() {
        super("Invalid order status transition");
    }

    public InvalidOrderTransitionException(String message) {
        super(message);
    }

    public HttpStatus getStatus() {
        return HttpStatus.valueOf(409);
    }
}
