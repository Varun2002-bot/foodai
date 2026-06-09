package com.foodai.restaurant.exception;

import com.foodai.common.exception.ResourceNotFoundException;

import java.util.UUID;

public class MenuItemNotFoundException extends ResourceNotFoundException {
    public MenuItemNotFoundException(UUID id) {
        super("Menu item", id);
    }
}

