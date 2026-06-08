package com.foodai.order.service;

import com.foodai.order.dto.request.PlaceOrderRequest;
import com.foodai.order.dto.request.UpdateDeliveryLocationRequest;
import com.foodai.order.dto.request.UpdateDeliveryStatusRequest;
import com.foodai.order.dto.request.UpdateOrderStatusRequest;
import com.foodai.order.dto.response.OrderResponse;

import java.util.List;
import java.util.UUID;

public interface OrderService {

    OrderResponse placeOrder(UUID customerUserId, String customerRole, String bearerToken, PlaceOrderRequest request);

    OrderResponse getOrder(UUID orderId, UUID requesterUserId, String requesterRole);

    List<OrderResponse> listMyOrders(UUID customerUserId);

    List<OrderResponse> listRestaurantOrders(UUID restaurantOwnerUserId);

    List<OrderResponse> listAvailableDeliveryOrders(UUID requesterUserId, String requesterRole);

    List<OrderResponse> listDeliveryPartnerOrders(UUID deliveryPartnerUserId, String requesterRole);

    OrderResponse updateStatus(UUID orderId, UUID requesterUserId, String requesterRole, String bearerToken, UpdateOrderStatusRequest request);

    OrderResponse claimDelivery(UUID orderId, UUID deliveryPartnerUserId, String requesterRole, String bearerToken);

    OrderResponse updateDeliveryStatus(UUID orderId, UUID deliveryPartnerUserId, String requesterRole, String bearerToken, UpdateDeliveryStatusRequest request);

    OrderResponse updateDeliveryLocation(UUID orderId, UUID deliveryPartnerUserId, String requesterRole, UpdateDeliveryLocationRequest request);
}
