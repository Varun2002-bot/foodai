package com.foodai.restaurant.dto.response;

import lombok.Builder;

import java.util.UUID;

@Builder
public record MenuItemSummaryResponse(
        UUID id,
        UUID restaurantId,
        String name,
        long priceCents,
        boolean available
) {
}

