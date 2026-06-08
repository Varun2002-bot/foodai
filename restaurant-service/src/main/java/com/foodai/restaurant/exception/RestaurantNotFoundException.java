package com.foodai.restaurant.exception;

import com.foodai.common.exception.ResourceNotFoundException;

import java.util.UUID;

public class RestaurantNotFoundException extends ResourceNotFoundException {
    public RestaurantNotFoundException(UUID id) {
        super("Restaurant", id);
    }
}

