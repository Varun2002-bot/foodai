package com.foodai.restaurant.dto.response;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record RestaurantResponse(
        UUID id,
        UUID ownerUserId,
        String name,
        String description,
        String address,
        String phone,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {
}

