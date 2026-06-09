package com.foodai.order.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public record SendNotificationRequestDto(
        UUID recipientUserId,
        @JsonProperty("channel") String channel,
        String subject,
        String message
) {
}

