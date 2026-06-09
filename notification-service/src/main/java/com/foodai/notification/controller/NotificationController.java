package com.foodai.notification.controller;

import com.foodai.common.dto.ApiResponse;
import com.foodai.common.utils.ResponseBuilder;
import com.foodai.notification.dto.response.NotificationResponse;
import com.foodai.notification.security.AuthenticatedUser;
import com.foodai.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<NotificationResponse>>> listMyNotifications(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        List<NotificationResponse> notifications = notificationService.listForUser(authenticatedUser.id());
        return ResponseEntity.ok(ResponseBuilder.success("Notifications fetched successfully", notifications));
    }
}

