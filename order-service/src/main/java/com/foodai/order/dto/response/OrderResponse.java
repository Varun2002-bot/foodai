package com.foodai.order.dto.response;

import com.foodai.order.entity.DeliveryStatus;
import com.foodai.order.entity.OrderStatus;
import lombok.Builder;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Builder
public record OrderResponse(
        UUID id,
        UUID customerUserId,
        UUID restaurantId,
        UUID restaurantOwnerUserId,
        UUID deliveryPartnerUserId,
        OrderStatus status,
        DeliveryStatus deliveryStatus,
        long totalCents,
        Double deliveryLatitude,
        Double deliveryLongitude,
        Instant deliveryLocationUpdatedAt,
        List<OrderItemResponse> items,
        Instant createdAt,
        Instant updatedAt
) {
}
