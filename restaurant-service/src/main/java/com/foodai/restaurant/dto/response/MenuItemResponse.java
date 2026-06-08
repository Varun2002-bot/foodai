package com.foodai.restaurant.dto.response;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record MenuItemResponse(
        UUID id,
        UUID restaurantId,
        String name,
        String description,
        long priceCents,
        boolean available,
        Instant createdAt,
        Instant updatedAt
) {
}

