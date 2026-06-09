package com.foodai.notification.dto.request;

import com.foodai.notification.entity.NotificationChannel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

@Data
public class SendNotificationRequest {

    @NotNull
    private UUID recipientUserId;

    @NotNull
    private NotificationChannel channel;

    @Size(max = 200)
    private String subject;

    @NotBlank
    @Size(max = 4000)
    private String message;
}

