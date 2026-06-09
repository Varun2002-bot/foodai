package com.foodai.order.client.dto;

import java.util.UUID;

public record MenuItemSummaryDto(
        UUID id,
        UUID restaurantId,
        String name,
        long priceCents,
        boolean available
) {
}

