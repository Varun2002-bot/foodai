package com.foodai.order.client;

import com.foodai.common.dto.ApiResponse;
import com.foodai.order.client.dto.SendNotificationRequestDto;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class NotificationClient {

    private final RestClient restClient;

    public NotificationClient(@Qualifier("notificationRestClient") RestClient notificationRestClient) {
        this.restClient = notificationRestClient;
    }

    public void sendInApp(String bearerToken, UUID recipientUserId, String subject, String message) {
        restClient.post()
                .uri("/api/v1/internal/notifications/send")
                .header(HttpHeaders.AUTHORIZATION, bearerToken)
                .body(new SendNotificationRequestDto(recipientUserId, "IN_APP", subject, message))
                .retrieve()
                .body(new ParameterizedTypeReference<ApiResponse<Object>>() {});
    }
}
