package com.foodai.order.service.impl;

import com.foodai.common.exception.BusinessException;
import com.foodai.order.client.NotificationClient;
import com.foodai.order.client.RestaurantClient;
import com.foodai.order.client.dto.MenuItemSummaryDto;
import com.foodai.order.client.dto.RestaurantDto;
import com.foodai.order.dto.request.UpdateDeliveryLocationRequest;
import com.foodai.order.dto.request.UpdateDeliveryStatusRequest;
import com.foodai.order.dto.request.PlaceOrderItemRequest;
import com.foodai.order.dto.request.PlaceOrderRequest;
import com.foodai.order.dto.request.UpdateOrderStatusRequest;
import com.foodai.order.dto.response.OrderItemResponse;
import com.foodai.order.dto.response.OrderResponse;
import com.foodai.order.entity.DeliveryStatus;
import com.foodai.order.entity.Order;
import com.foodai.order.entity.OrderItem;
import com.foodai.order.entity.OrderStatus;
import com.foodai.order.exception.OrderNotFoundException;
import com.foodai.order.repository.OrderRepository;
import com.foodai.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final Map<OrderStatus, EnumSet<OrderStatus>> ORDER_TRANSITIONS = new EnumMap<>(OrderStatus.class);
    private static final Map<DeliveryStatus, EnumSet<DeliveryStatus>> DELIVERY_TRANSITIONS = new EnumMap<>(DeliveryStatus.class);

    static {
        ORDER_TRANSITIONS.put(OrderStatus.PLACED, EnumSet.of(OrderStatus.ACCEPTED, OrderStatus.CANCELED));
        ORDER_TRANSITIONS.put(OrderStatus.ACCEPTED, EnumSet.of(OrderStatus.COMPLETED, OrderStatus.CANCELED));
        ORDER_TRANSITIONS.put(OrderStatus.COMPLETED, EnumSet.noneOf(OrderStatus.class));
        ORDER_TRANSITIONS.put(OrderStatus.CANCELED, EnumSet.noneOf(OrderStatus.class));

        DELIVERY_TRANSITIONS.put(DeliveryStatus.UNASSIGNED, EnumSet.of(DeliveryStatus.ASSIGNED));
        DELIVERY_TRANSITIONS.put(DeliveryStatus.ASSIGNED, EnumSet.of(DeliveryStatus.PICKED_UP));
        DELIVERY_TRANSITIONS.put(DeliveryStatus.PICKED_UP, EnumSet.of(DeliveryStatus.IN_TRANSIT));
        DELIVERY_TRANSITIONS.put(DeliveryStatus.IN_TRANSIT, EnumSet.of(DeliveryStatus.ARRIVED));
        DELIVERY_TRANSITIONS.put(DeliveryStatus.ARRIVED, EnumSet.of(DeliveryStatus.DELIVERED));
        DELIVERY_TRANSITIONS.put(DeliveryStatus.DELIVERED, EnumSet.noneOf(DeliveryStatus.class));
    }

    private final OrderRepository orderRepository;
    private final RestaurantClient restaurantClient;
    private final NotificationClient notificationClient;

    @Override
    @Transactional
    public OrderResponse placeOrder(UUID customerUserId, String customerRole, String bearerToken, PlaceOrderRequest request) {
        if (!"CUSTOMER".equalsIgnoreCase(customerRole) && !"ADMIN".equalsIgnoreCase(customerRole)) {
            throw new BusinessException("Only customers can place orders", HttpStatus.FORBIDDEN);
        }

        RestaurantDto restaurant = restaurantClient.getActiveRestaurant(request.getRestaurantId());
        if (!restaurant.active()) {
            throw new BusinessException("Restaurant is not active", HttpStatus.BAD_REQUEST);
        }

        List<UUID> itemIds = request.getItems().stream().map(PlaceOrderItemRequest::getMenuItemId).toList();
        List<MenuItemSummaryDto> menuItems = restaurantClient.getMenuItemsByIds(bearerToken, itemIds);

        Map<UUID, MenuItemSummaryDto> itemById = new HashMap<>();
        for (MenuItemSummaryDto menuItem : menuItems) {
            itemById.put(menuItem.id(), menuItem);
        }

        long totalCents = 0;
        Order order = Order.builder()
                .customerUserId(customerUserId)
                .restaurantId(restaurant.id())
                .restaurantOwnerUserId(restaurant.ownerUserId())
                .status(OrderStatus.PLACED)
                .totalCents(0)
                .build();

        for (PlaceOrderItemRequest itemRequest : request.getItems()) {
            MenuItemSummaryDto menuItem = itemById.get(itemRequest.getMenuItemId());
            if (menuItem == null) {
                throw new BusinessException("Menu item not found: " + itemRequest.getMenuItemId(), HttpStatus.BAD_REQUEST);
            }
            if (!menuItem.restaurantId().equals(request.getRestaurantId())) {
                throw new BusinessException("Menu item does not belong to the selected restaurant", HttpStatus.BAD_REQUEST);
            }
            if (!menuItem.available()) {
                throw new BusinessException("Menu item is not available: " + menuItem.name(), HttpStatus.BAD_REQUEST);
            }

            long lineTotal = Math.multiplyExact(menuItem.priceCents(), (long) itemRequest.getQuantity());
            totalCents = Math.addExact(totalCents, lineTotal);

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .menuItemId(menuItem.id())
                    .nameSnapshot(menuItem.name())
                    .priceCentsSnapshot(menuItem.priceCents())
                    .quantity(itemRequest.getQuantity())
                    .build();
            order.getItems().add(orderItem);
        }

        order.setTotalCents(totalCents);
        Order saved = orderRepository.save(order);

        notificationClient.sendInApp(
                bearerToken,
                customerUserId,
                "Order placed",
                "Your order " + saved.getId() + " has been placed successfully."
        );

        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID orderId, UUID requesterUserId, String requesterRole) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        boolean isAdmin = "ADMIN".equalsIgnoreCase(requesterRole);
        boolean isCustomer = order.getCustomerUserId().equals(requesterUserId);
        boolean isRestaurantOwner = order.getRestaurantOwnerUserId().equals(requesterUserId);
        boolean isDeliveryPartner = requesterUserId.equals(order.getDeliveryPartnerUserId());

        if (!isAdmin && !isCustomer && !isRestaurantOwner && !isDeliveryPartner) {
            throw new BusinessException("You do not have access to this order", HttpStatus.FORBIDDEN);
        }

        return toResponse(order);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> listMyOrders(UUID customerUserId) {
        return orderRepository.findByCustomerUserIdOrderByCreatedAtDesc(customerUserId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> listRestaurantOrders(UUID restaurantOwnerUserId) {
        return orderRepository.findByRestaurantOwnerUserIdOrderByCreatedAtDesc(restaurantOwnerUserId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> listAvailableDeliveryOrders(UUID requesterUserId, String requesterRole) {
        requireDeliveryPartnerOrAdmin(requesterRole);
        return orderRepository.findByStatusAndDeliveryPartnerUserIdIsNullOrderByCreatedAtAsc(OrderStatus.ACCEPTED)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> listDeliveryPartnerOrders(UUID deliveryPartnerUserId, String requesterRole) {
        requireDeliveryPartnerOrAdmin(requesterRole);
        return orderRepository.findByDeliveryPartnerUserIdOrderByCreatedAtDesc(deliveryPartnerUserId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public OrderResponse updateStatus(UUID orderId, UUID requesterUserId, String requesterRole, String bearerToken, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        boolean isAdmin = "ADMIN".equalsIgnoreCase(requesterRole);
        boolean isRestaurantOwner = order.getRestaurantOwnerUserId().equals(requesterUserId);
        boolean isCustomer = order.getCustomerUserId().equals(requesterUserId);

        validateOrderTransition(order.getStatus(), request.getStatus());

        if (request.getStatus() == OrderStatus.CANCELED) {
            if (!isAdmin && !isCustomer) {
                throw new BusinessException("Only the customer (or admin) can cancel an order", HttpStatus.FORBIDDEN);
            }
        } else if (!isAdmin && !isRestaurantOwner) {
            throw new BusinessException("Only the restaurant owner (or admin) can update order status", HttpStatus.FORBIDDEN);
        }
        if (request.getStatus() == OrderStatus.COMPLETED && order.getDeliveryPartnerUserId() != null) {
            throw new BusinessException("Assigned delivery orders must be completed by the delivery workflow", HttpStatus.BAD_REQUEST);
        }

        order.setStatus(request.getStatus());
        if (request.getStatus() == OrderStatus.CANCELED) {
            order.setDeliveryStatus(DeliveryStatus.UNASSIGNED);
            order.setDeliveryPartnerUserId(null);
        }
        Order saved = orderRepository.save(order);
        notificationClient.sendInApp(
                bearerToken,
                saved.getCustomerUserId(),
                "Order status updated",
                "Your order " + saved.getId() + " is now " + saved.getStatus() + "."
        );
        return toResponse(saved);
    }

    @Override
    @Transactional
    public OrderResponse claimDelivery(UUID orderId, UUID deliveryPartnerUserId, String requesterRole, String bearerToken) {
        requireDeliveryPartnerOrAdmin(requesterRole);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        if (order.getStatus() != OrderStatus.ACCEPTED) {
            throw new BusinessException("Only accepted orders can be claimed for delivery", HttpStatus.BAD_REQUEST);
        }
        if (order.getDeliveryPartnerUserId() != null) {
            throw new BusinessException("Delivery has already been assigned", HttpStatus.CONFLICT);
        }

        order.setDeliveryPartnerUserId(deliveryPartnerUserId);
        order.setDeliveryStatus(DeliveryStatus.ASSIGNED);
        Order saved = orderRepository.save(order);
        notificationClient.sendInApp(
                bearerToken,
                saved.getCustomerUserId(),
                "Delivery partner assigned",
                "A delivery partner has accepted your order " + saved.getId() + "."
        );
        return toResponse(saved);
    }

    @Override
    @Transactional
    public OrderResponse updateDeliveryStatus(UUID orderId, UUID deliveryPartnerUserId, String requesterRole, String bearerToken, UpdateDeliveryStatusRequest request) {
        Order order = getAssignedDeliveryOrder(orderId, deliveryPartnerUserId, requesterRole);
        validateDeliveryTransition(order.getDeliveryStatus(), request.getStatus());

        order.setDeliveryStatus(request.getStatus());
        if (request.getStatus() == DeliveryStatus.DELIVERED) {
            validateOrderTransition(order.getStatus(), OrderStatus.COMPLETED);
            order.setStatus(OrderStatus.COMPLETED);
        }

        Order saved = orderRepository.save(order);
        notificationClient.sendInApp(
                bearerToken,
                saved.getCustomerUserId(),
                "Delivery status updated",
                "Your delivery is now " + saved.getDeliveryStatus() + "."
        );
        return toResponse(saved);
    }

    @Override
    @Transactional
    public OrderResponse updateDeliveryLocation(UUID orderId, UUID deliveryPartnerUserId, String requesterRole, UpdateDeliveryLocationRequest request) {
        Order order = getAssignedDeliveryOrder(orderId, deliveryPartnerUserId, requesterRole);
        if (order.getDeliveryStatus() == DeliveryStatus.DELIVERED) {
            throw new BusinessException("Delivered orders cannot update location", HttpStatus.BAD_REQUEST);
        }

        order.setDeliveryLatitude(request.getLatitude());
        order.setDeliveryLongitude(request.getLongitude());
        order.setDeliveryLocationUpdatedAt(Instant.now());
        return toResponse(orderRepository.save(order));
    }

    private Order getAssignedDeliveryOrder(UUID orderId, UUID deliveryPartnerUserId, String requesterRole) {
        requireDeliveryPartnerOrAdmin(requesterRole);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
        boolean isAdmin = "ADMIN".equalsIgnoreCase(requesterRole);
        if (!isAdmin && !deliveryPartnerUserId.equals(order.getDeliveryPartnerUserId())) {
            throw new BusinessException("You do not have access to this delivery", HttpStatus.FORBIDDEN);
        }
        return order;
    }

    private void requireDeliveryPartnerOrAdmin(String role) {
        if (!"DELIVERY_PARTNER".equalsIgnoreCase(role) && !"ADMIN".equalsIgnoreCase(role)) {
            throw new BusinessException("Only delivery partners can access this workflow", HttpStatus.FORBIDDEN);
        }
    }

    private void validateOrderTransition(OrderStatus current, OrderStatus requested) {
        if (!ORDER_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(OrderStatus.class)).contains(requested)) {
            throw new BusinessException("Invalid order status transition from " + current + " to " + requested, HttpStatus.BAD_REQUEST);
        }
    }

    private void validateDeliveryTransition(DeliveryStatus current, DeliveryStatus requested) {
        if (!DELIVERY_TRANSITIONS.getOrDefault(current, EnumSet.noneOf(DeliveryStatus.class)).contains(requested)) {
            throw new BusinessException("Invalid delivery status transition from " + current + " to " + requested, HttpStatus.BAD_REQUEST);
        }
    }

    private OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .customerUserId(order.getCustomerUserId())
                .restaurantId(order.getRestaurantId())
                .restaurantOwnerUserId(order.getRestaurantOwnerUserId())
                .deliveryPartnerUserId(order.getDeliveryPartnerUserId())
                .status(order.getStatus())
                .deliveryStatus(order.getDeliveryStatus())
                .totalCents(order.getTotalCents())
                .deliveryLatitude(order.getDeliveryLatitude())
                .deliveryLongitude(order.getDeliveryLongitude())
                .deliveryLocationUpdatedAt(order.getDeliveryLocationUpdatedAt())
                .items(order.getItems().stream().map(this::toItemResponse).toList())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

    private OrderItemResponse toItemResponse(OrderItem item) {
        return OrderItemResponse.builder()
                .id(item.getId())
                .menuItemId(item.getMenuItemId())
                .name(item.getNameSnapshot())
                .priceCents(item.getPriceCentsSnapshot())
                .quantity(item.getQuantity())
                .build();
    }
}
