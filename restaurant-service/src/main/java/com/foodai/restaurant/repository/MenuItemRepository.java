package com.foodai.restaurant.repository;

import com.foodai.restaurant.entity.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MenuItemRepository extends JpaRepository<MenuItem, UUID> {

    @Query("select mi from MenuItem mi where mi.restaurant.id = :restaurantId order by mi.name asc")
    List<MenuItem> findByRestaurantId(@Param("restaurantId") UUID restaurantId);

    List<MenuItem> findByIdIn(List<UUID> ids);
}

