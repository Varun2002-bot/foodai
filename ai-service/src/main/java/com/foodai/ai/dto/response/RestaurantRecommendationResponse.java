package com.foodai.ai.dto.response;

import lombok.Builder;

import java.util.UUID;

@Builder
public record RestaurantRecommendationResponse(
        UUID restaurantId,
        String name,
        double score
) {
}

