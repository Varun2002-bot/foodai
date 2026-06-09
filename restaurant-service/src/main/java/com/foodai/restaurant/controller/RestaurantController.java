package com.foodai.restaurant.controller;

import com.foodai.common.dto.ApiResponse;
import com.foodai.common.utils.ResponseBuilder;
import com.foodai.restaurant.dto.request.CreateRestaurantRequest;
import com.foodai.restaurant.dto.request.UpdateRestaurantRequest;
import com.foodai.restaurant.dto.response.RestaurantResponse;
import com.foodai.restaurant.security.AuthenticatedUser;
import com.foodai.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<RestaurantResponse>>> listActive(@RequestParam(required = false) String query) {
        List<RestaurantResponse> restaurants = restaurantService.listActive(query);
        return ResponseEntity.ok(ResponseBuilder.success("Restaurants fetched successfully", restaurants));
    }

    @GetMapping("/{restaurantId}")
    public ResponseEntity<ApiResponse<RestaurantResponse>> getActive(@PathVariable UUID restaurantId) {
        RestaurantResponse restaurant = restaurantService.getActive(restaurantId);
        return ResponseEntity.ok(ResponseBuilder.success("Restaurant fetched successfully", restaurant));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<RestaurantResponse>>> listOwned(@AuthenticationPrincipal AuthenticatedUser authenticatedUser) {
        List<RestaurantResponse> restaurants = restaurantService.listOwned(authenticatedUser.id());
        return ResponseEntity.ok(ResponseBuilder.success("Your restaurants fetched successfully", restaurants));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RestaurantResponse>> create(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @Valid @RequestBody CreateRestaurantRequest request
    ) {
        RestaurantResponse created = restaurantService.create(authenticatedUser.id(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBuilder.success("Restaurant created successfully", created));
    }

    @PutMapping("/{restaurantId}")
    public ResponseEntity<ApiResponse<RestaurantResponse>> update(
            @PathVariable UUID restaurantId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @Valid @RequestBody UpdateRestaurantRequest request
    ) {
        RestaurantResponse updated = restaurantService.update(
                restaurantId,
                authenticatedUser.id(),
                authenticatedUser.role(),
                request
        );
        return ResponseEntity.ok(ResponseBuilder.success("Restaurant updated successfully", updated));
    }
}

