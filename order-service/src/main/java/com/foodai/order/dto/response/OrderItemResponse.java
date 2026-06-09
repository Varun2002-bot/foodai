package com.foodai.order.dto.response;

import lombok.Builder;

import java.util.UUID;

@Builder
public record OrderItemResponse(
        UUID id,
        UUID menuItemId,
        String name,
        long priceCents,
        int quantity
) {
}

