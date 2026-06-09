package com.foodai.ai.service;

import com.foodai.ai.dto.response.RestaurantRecommendationResponse;

import java.util.List;
import java.util.UUID;

public interface RecommendationService {
    List<RestaurantRecommendationResponse> recommendRestaurants(UUID userId, String query, int limit);
}

