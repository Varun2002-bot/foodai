package com.foodai.notification.service;

import com.foodai.notification.dto.request.SendNotificationRequest;
import com.foodai.notification.dto.response.NotificationResponse;

import java.util.List;
import java.util.UUID;

public interface NotificationService {

    NotificationResponse send(SendNotificationRequest request);

    List<NotificationResponse> listForUser(UUID recipientUserId);
}

