package com.foodai.order.client;

import com.foodai.common.dto.ApiResponse;
import com.foodai.common.exception.BusinessException;
import com.foodai.order.client.dto.MenuItemSummaryDto;
import com.foodai.order.client.dto.MenuItemsByIdsRequestDto;
import com.foodai.order.client.dto.RestaurantDto;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.UUID;

@Component
public class RestaurantClient {

    private final RestClient restClient;

    public RestaurantClient(@Qualifier("restaurantRestClient") RestClient restaurantRestClient) {
        this.restClient = restaurantRestClient;
    }

    public RestaurantDto getActiveRestaurant(UUID restaurantId) {
        try {
            ApiResponse<RestaurantDto> response = restClient.get()
                    .uri("/api/v1/restaurants/{id}", restaurantId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (response == null || response.data() == null) {
                throw new BusinessException("Restaurant service returned empty response");
            }

            return response.data();
        } catch (HttpStatusCodeException exception) {
            if (exception.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new BusinessException("Restaurant not found", HttpStatus.NOT_FOUND);
            }
            throw new BusinessException("Failed to fetch restaurant details from restaurant-service");
        }
    }

    public List<MenuItemSummaryDto> getMenuItemsByIds(String bearerToken, List<UUID> ids) {
        try {
            ApiResponse<List<MenuItemSummaryDto>> response = restClient.post()
                    .uri("/api/v1/internal/menu-items/by-ids")
                    .header(HttpHeaders.AUTHORIZATION, bearerToken)
                    .body(new MenuItemsByIdsRequestDto(ids))
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (response == null || response.data() == null) {
                throw new BusinessException("Restaurant service returned empty response");
            }

            return response.data();
        } catch (HttpStatusCodeException exception) {
            throw new BusinessException("Failed to fetch menu item details from restaurant-service");
        }
    }
}
