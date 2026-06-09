package com.foodai.restaurant.service;

import com.foodai.restaurant.dto.request.CreateRestaurantRequest;
import com.foodai.restaurant.dto.request.UpdateRestaurantRequest;
import com.foodai.restaurant.dto.response.RestaurantResponse;

import java.util.List;
import java.util.UUID;

public interface RestaurantService {

    RestaurantResponse create(UUID ownerUserId, CreateRestaurantRequest request);

    RestaurantResponse update(UUID restaurantId, UUID requesterUserId, String requesterRole, UpdateRestaurantRequest request);

    RestaurantResponse getActive(UUID restaurantId);

    List<RestaurantResponse> listActive(String query);

    List<RestaurantResponse> listOwned(UUID ownerUserId);
}

