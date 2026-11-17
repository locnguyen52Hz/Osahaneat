package com.example.restaurant.management.Payload.Request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public class AddToCartRequest {

    @NotEmpty
    @Valid
    private List<CartItemRequest> cartItems;

    public List<CartItemRequest> getCartItems() {
        return cartItems;
    }

    public void setCartItems(List<CartItemRequest> cartItems) {
        this.cartItems = cartItems;
    }
}
