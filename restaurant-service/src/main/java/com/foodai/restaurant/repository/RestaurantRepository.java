package com.foodai.restaurant.repository;

import com.foodai.restaurant.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RestaurantRepository extends JpaRepository<Restaurant, UUID> {

    List<Restaurant> findByActiveTrueOrderByNameAsc();

    List<Restaurant> findByActiveTrueAndNameContainingIgnoreCaseOrderByNameAsc(String name);

    Optional<Restaurant> findByIdAndActiveTrue(UUID id);

    List<Restaurant> findByOwnerUserIdOrderByCreatedAtDesc(UUID ownerUserId);
}

