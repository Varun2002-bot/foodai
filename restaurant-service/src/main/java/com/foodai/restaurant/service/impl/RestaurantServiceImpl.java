package com.foodai.restaurant.service.impl;

import com.foodai.common.exception.BusinessException;
import com.foodai.restaurant.dto.request.CreateRestaurantRequest;
import com.foodai.restaurant.dto.request.UpdateRestaurantRequest;
import com.foodai.restaurant.dto.response.RestaurantResponse;
import com.foodai.restaurant.entity.Restaurant;
import com.foodai.restaurant.exception.RestaurantNotFoundException;
import com.foodai.restaurant.repository.RestaurantRepository;
import com.foodai.restaurant.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;

    @Override
    @Transactional
    public RestaurantResponse create(UUID ownerUserId, CreateRestaurantRequest request) {
        Restaurant restaurant = Restaurant.builder()
                .ownerUserId(ownerUserId)
                .name(request.getName())
                .description(request.getDescription())
                .address(request.getAddress())
                .phone(request.getPhone())
                .active(true)
                .build();

        Restaurant saved = restaurantRepository.save(restaurant);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public RestaurantResponse update(UUID restaurantId, UUID requesterUserId, String requesterRole, UpdateRestaurantRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(restaurantId));

        if (!"ADMIN".equalsIgnoreCase(requesterRole) && !restaurant.getOwnerUserId().equals(requesterUserId)) {
            throw new BusinessException("You do not have permission to modify this restaurant", HttpStatus.FORBIDDEN);
        }

        if (request.getName() != null) restaurant.setName(request.getName());
        if (request.getDescription() != null) restaurant.setDescription(request.getDescription());
        if (request.getAddress() != null) restaurant.setAddress(request.getAddress());
        if (request.getPhone() != null) restaurant.setPhone(request.getPhone());
        if (request.getActive() != null) restaurant.setActive(request.getActive());

        Restaurant saved = restaurantRepository.save(restaurant);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public RestaurantResponse getActive(UUID restaurantId) {
        Restaurant restaurant = restaurantRepository.findByIdAndActiveTrue(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(restaurantId));
        return toResponse(restaurant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RestaurantResponse> listActive(String query) {
        List<Restaurant> restaurants = (query == null || query.isBlank())
                ? restaurantRepository.findByActiveTrueOrderByNameAsc()
                : restaurantRepository.findByActiveTrueAndNameContainingIgnoreCaseOrderByNameAsc(query.trim());
        return restaurants.stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RestaurantResponse> listOwned(UUID ownerUserId) {
        return restaurantRepository.findByOwnerUserIdOrderByCreatedAtDesc(ownerUserId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private RestaurantResponse toResponse(Restaurant restaurant) {
        return RestaurantResponse.builder()
                .id(restaurant.getId())
                .ownerUserId(restaurant.getOwnerUserId())
                .name(restaurant.getName())
                .description(restaurant.getDescription())
                .address(restaurant.getAddress())
                .phone(restaurant.getPhone())
                .active(restaurant.isActive())
                .createdAt(restaurant.getCreatedAt())
                .updatedAt(restaurant.getUpdatedAt())
                .build();
    }
}

