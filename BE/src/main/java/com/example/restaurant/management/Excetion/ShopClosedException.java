package com.example.restaurant.management.Excetion;

import org.springframework.http.HttpStatus;

public class ShopClosedException extends RuntimeException {

    public ShopClosedException() {
        super("Shop is closed");
    }

    public ShopClosedException(String message) {
        super(message);
    }

    public HttpStatus getStatus() {
        return HttpStatus.valueOf(422);
    }
}