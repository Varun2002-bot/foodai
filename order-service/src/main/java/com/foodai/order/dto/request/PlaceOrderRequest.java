package com.foodai.order.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class PlaceOrderRequest {

    @NotNull
    private UUID restaurantId;

    @Valid
    @NotEmpty
    private List<PlaceOrderItemRequest> items;
}

