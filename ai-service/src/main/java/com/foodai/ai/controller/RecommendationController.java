package com.foodai.ai.controller;

import com.foodai.ai.dto.response.RestaurantRecommendationResponse;
import com.foodai.ai.security.AuthenticatedUser;
import com.foodai.ai.service.RecommendationService;
import com.foodai.common.dto.ApiResponse;
import com.foodai.common.utils.ResponseBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping("/recommendations/restaurants")
    public ResponseEntity<ApiResponse<List<RestaurantRecommendationResponse>>> recommendRestaurants(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "5") int limit
    ) {
        List<RestaurantRecommendationResponse> recommendations = recommendationService.recommendRestaurants(
                authenticatedUser.id(),
                query,
                limit
        );
        return ResponseEntity.ok(ResponseBuilder.success("Recommendations fetched successfully", recommendations));
    }
}

