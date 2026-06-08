package com.foodai.ai.client;

import com.foodai.ai.client.dto.RestaurantDto;
import com.foodai.common.dto.ApiResponse;
import com.foodai.common.exception.BusinessException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class RestaurantClient {

    private final RestClient restClient;

    public RestaurantClient(RestClient restaurantRestClient) {
        this.restClient = restaurantRestClient;
    }

    public List<RestaurantDto> listActive(String query) {
        try {
            ApiResponse<List<RestaurantDto>> response = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/restaurants")
                            .queryParamIfPresent("query", query == null || query.isBlank() ? java.util.Optional.empty() : java.util.Optional.of(query))
                            .build()
                    )
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});

            if (response == null || response.data() == null) {
                throw new BusinessException("Restaurant service returned empty response");
            }

            return response.data();
        } catch (HttpStatusCodeException exception) {
            throw new BusinessException("Failed to fetch restaurants from restaurant-service", HttpStatus.BAD_GATEWAY);
        }
    }
}

