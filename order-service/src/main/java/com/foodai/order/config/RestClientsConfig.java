package com.foodai.order.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientsConfig {

    @Bean
    public RestClient restaurantRestClient(
            RestClient.Builder builder,
            @Value("${services.restaurant.base-url}") String baseUrl
    ) {
        return builder.baseUrl(baseUrl).build();
    }

    @Bean
    public RestClient notificationRestClient(
            RestClient.Builder builder,
            @Value("${services.notification.base-url}") String baseUrl
    ) {
        return builder.baseUrl(baseUrl).build();
    }
}

