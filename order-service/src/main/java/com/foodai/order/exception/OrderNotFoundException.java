package com.foodai.order.exception;

import com.foodai.common.exception.ResourceNotFoundException;

import java.util.UUID;

public class OrderNotFoundException extends ResourceNotFoundException {
    public OrderNotFoundException(UUID id) {
        super("Order", id);
    }
}

