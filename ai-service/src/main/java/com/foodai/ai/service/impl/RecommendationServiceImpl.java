package com.foodai.ai.service.impl;

import com.foodai.ai.client.RestaurantClient;
import com.foodai.ai.client.dto.RestaurantDto;
import com.foodai.ai.dto.response.RestaurantRecommendationResponse;
import com.foodai.ai.service.RecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl implements RecommendationService {

    private final RestaurantClient restaurantClient;

    @Override
    public List<RestaurantRecommendationResponse> recommendRestaurants(UUID userId, String query, int limit) {
        List<RestaurantDto> restaurants = restaurantClient.listActive(query);
        return restaurants.stream()
                .map(r -> RestaurantRecommendationResponse.builder()
                        .restaurantId(r.id())
                        .name(r.name())
                        .score(score(userId, r.id()))
                        .build())
                .sorted(Comparator.comparingDouble(RestaurantRecommendationResponse::score).reversed())
                .limit(Math.max(1, limit))
                .toList();
    }

    private double score(UUID userId, UUID restaurantId) {
        long mixed = ((long) userId.hashCode() << 32) ^ restaurantId.hashCode();
        long positive = mixed & 0x7fffffffffffffffL;
        return (positive % 1000) / 1000.0;
    }
}

