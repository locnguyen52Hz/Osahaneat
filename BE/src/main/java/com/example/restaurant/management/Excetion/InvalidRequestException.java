package com.example.restaurant.management.Excetion;

import org.springframework.http.HttpStatus;

public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException() {
        super("Invalid request");
    }
    public InvalidRequestException(String message) {
        super(message);
    }

    public HttpStatus getStatus() {
        return HttpStatus.valueOf(400);
    }
}
