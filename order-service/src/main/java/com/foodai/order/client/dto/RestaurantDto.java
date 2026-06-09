package com.foodai.order.client.dto;

import java.util.UUID;

public record RestaurantDto(
        UUID id,
        UUID ownerUserId,
        String name,
        boolean active
)
{
}

