package com.foodai.order.controller;

import com.foodai.common.dto.ApiResponse;
import com.foodai.common.utils.ResponseBuilder;
import com.foodai.order.dto.request.PlaceOrderRequest;
import com.foodai.order.dto.request.UpdateDeliveryLocationRequest;
import com.foodai.order.dto.request.UpdateDeliveryStatusRequest;
import com.foodai.order.dto.request.UpdateOrderStatusRequest;
import com.foodai.order.dto.response.OrderResponse;
import com.foodai.order.security.AuthenticatedUser;
import com.foodai.order.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> placeOrder(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
            @Valid @RequestBody PlaceOrderRequest request
    ) {
        OrderResponse placed = orderService.placeOrder(
                authenticatedUser.id(),
                authenticatedUser.role(),
                authorizationHeader,
                request
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBuilder.success("Order placed successfully", placed));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> listMyOrders(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        List<OrderResponse> orders = orderService.listMyOrders(authenticatedUser.id());
        return ResponseEntity.ok(ResponseBuilder.success("Orders fetched successfully", orders));
    }

    @GetMapping("/restaurant")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> listRestaurantOrders(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        List<OrderResponse> orders = orderService.listRestaurantOrders(authenticatedUser.id());
        return ResponseEntity.ok(ResponseBuilder.success("Restaurant orders fetched successfully", orders));
    }

    @GetMapping("/delivery/available")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> listAvailableDeliveryOrders(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        List<OrderResponse> orders = orderService.listAvailableDeliveryOrders(
                authenticatedUser.id(),
                authenticatedUser.role()
        );
        return ResponseEntity.ok(ResponseBuilder.success("Available delivery orders fetched successfully", orders));
    }

    @GetMapping("/delivery/me")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> listMyDeliveryOrders(
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        List<OrderResponse> orders = orderService.listDeliveryPartnerOrders(
                authenticatedUser.id(),
                authenticatedUser.role()
        );
        return ResponseEntity.ok(ResponseBuilder.success("Delivery orders fetched successfully", orders));
    }

    @GetMapping("/{orderId}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(
            @PathVariable UUID orderId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser
    ) {
        OrderResponse order = orderService.getOrder(orderId, authenticatedUser.id(), authenticatedUser.role());
        return ResponseEntity.ok(ResponseBuilder.success("Order fetched successfully", order));
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateStatus(
            @PathVariable UUID orderId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        OrderResponse updated = orderService.updateStatus(
                orderId,
                authenticatedUser.id(),
                authenticatedUser.role(),
                authorizationHeader,
                request
        );
        return ResponseEntity.ok(ResponseBuilder.success("Order status updated successfully", updated));
    }

    @PatchMapping("/{orderId}/delivery/claim")
    public ResponseEntity<ApiResponse<OrderResponse>> claimDelivery(
            @PathVariable UUID orderId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader
    ) {
        OrderResponse updated = orderService.claimDelivery(
                orderId,
                authenticatedUser.id(),
                authenticatedUser.role(),
                authorizationHeader
        );
        return ResponseEntity.ok(ResponseBuilder.success("Delivery claimed successfully", updated));
    }

    @PatchMapping("/{orderId}/delivery/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateDeliveryStatus(
            @PathVariable UUID orderId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
            @Valid @RequestBody UpdateDeliveryStatusRequest request
    ) {
        OrderResponse updated = orderService.updateDeliveryStatus(
                orderId,
                authenticatedUser.id(),
                authenticatedUser.role(),
                authorizationHeader,
                request
        );
        return ResponseEntity.ok(ResponseBuilder.success("Delivery status updated successfully", updated));
    }

    @PatchMapping("/{orderId}/delivery/location")
    public ResponseEntity<ApiResponse<OrderResponse>> updateDeliveryLocation(
            @PathVariable UUID orderId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @Valid @RequestBody UpdateDeliveryLocationRequest request
    ) {
        OrderResponse updated = orderService.updateDeliveryLocation(
                orderId,
                authenticatedUser.id(),
                authenticatedUser.role(),
                request
        );
        return ResponseEntity.ok(ResponseBuilder.success("Delivery location updated successfully", updated));
    }
}
