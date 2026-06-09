package com.foodai.order.repository;

import com.foodai.order.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {

    List<Order> findByCustomerUserIdOrderByCreatedAtDesc(UUID customerUserId);

    List<Order> findByRestaurantOwnerUserIdOrderByCreatedAtDesc(UUID restaurantOwnerUserId);

    List<Order> findByDeliveryPartnerUserIdOrderByCreatedAtDesc(UUID deliveryPartnerUserId);

    List<Order> findByStatusAndDeliveryPartnerUserIdIsNullOrderByCreatedAtAsc(com.foodai.order.entity.OrderStatus status);

    Optional<Order> findByIdAndCustomerUserId(UUID id, UUID customerUserId);
}
