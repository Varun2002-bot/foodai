package com.foodai.ai.client.dto;

import java.util.UUID;

public record RestaurantDto(
        UUID id,
        UUID ownerUserId,
        String name,
        String description,
        boolean active
) {
}

