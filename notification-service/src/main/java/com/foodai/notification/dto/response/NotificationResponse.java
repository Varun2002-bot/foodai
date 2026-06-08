package com.foodai.notification.dto.response;

import com.foodai.notification.entity.NotificationChannel;
import com.foodai.notification.entity.NotificationStatus;
import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record NotificationResponse(
        UUID id,
        UUID recipientUserId,
        NotificationChannel channel,
        String subject,
        String message,
        NotificationStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}

