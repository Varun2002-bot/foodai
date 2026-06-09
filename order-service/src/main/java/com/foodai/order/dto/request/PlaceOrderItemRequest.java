package com.foodai.order.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class PlaceOrderItemRequest {

    @NotNull
    private UUID menuItemId;

    @Min(1)
    private int quantity;
}

