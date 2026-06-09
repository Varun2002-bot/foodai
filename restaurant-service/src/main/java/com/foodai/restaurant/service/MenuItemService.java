package com.foodai.restaurant.service;

import com.foodai.restaurant.dto.request.CreateMenuItemRequest;
import com.foodai.restaurant.dto.request.UpdateMenuItemRequest;
import com.foodai.restaurant.dto.response.MenuItemResponse;
import com.foodai.restaurant.dto.response.MenuItemSummaryResponse;

import java.util.List;
import java.util.UUID;

public interface MenuItemService {

    MenuItemResponse create(UUID restaurantId, UUID requesterUserId, String requesterRole, CreateMenuItemRequest request);

    MenuItemResponse update(UUID restaurantId, UUID menuItemId, UUID requesterUserId, String requesterRole, UpdateMenuItemRequest request);

    List<MenuItemResponse> listByRestaurant(UUID restaurantId);

    List<MenuItemSummaryResponse> getByIds(List<UUID> ids);
}

