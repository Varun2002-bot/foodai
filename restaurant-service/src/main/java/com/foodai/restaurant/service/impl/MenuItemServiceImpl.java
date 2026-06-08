package com.foodai.restaurant.service.impl;

import com.foodai.common.exception.BusinessException;
import com.foodai.restaurant.dto.request.CreateMenuItemRequest;
import com.foodai.restaurant.dto.request.UpdateMenuItemRequest;
import com.foodai.restaurant.dto.response.MenuItemResponse;
import com.foodai.restaurant.dto.response.MenuItemSummaryResponse;
import com.foodai.restaurant.entity.MenuItem;
import com.foodai.restaurant.entity.Restaurant;
import com.foodai.restaurant.exception.MenuItemNotFoundException;
import com.foodai.restaurant.exception.RestaurantNotFoundException;
import com.foodai.restaurant.repository.MenuItemRepository;
import com.foodai.restaurant.repository.RestaurantRepository;
import com.foodai.restaurant.service.MenuItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MenuItemServiceImpl implements MenuItemService {

    private final RestaurantRepository restaurantRepository;
    private final MenuItemRepository menuItemRepository;

    @Override
    @Transactional
    public MenuItemResponse create(UUID restaurantId, UUID requesterUserId, String requesterRole, CreateMenuItemRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(restaurantId));

        if (!"ADMIN".equalsIgnoreCase(requesterRole) && !restaurant.getOwnerUserId().equals(requesterUserId)) {
            throw new BusinessException("You do not have permission to add menu items to this restaurant", HttpStatus.FORBIDDEN);
        }

        MenuItem menuItem = MenuItem.builder()
                .restaurant(restaurant)
                .name(request.getName())
                .description(request.getDescription())
                .priceCents(request.getPriceCents())
                .available(request.getAvailable() == null || request.getAvailable())
                .build();

        MenuItem saved = menuItemRepository.save(menuItem);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public MenuItemResponse update(UUID restaurantId, UUID menuItemId, UUID requesterUserId, String requesterRole, UpdateMenuItemRequest request) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new RestaurantNotFoundException(restaurantId));

        if (!"ADMIN".equalsIgnoreCase(requesterRole) && !restaurant.getOwnerUserId().equals(requesterUserId)) {
            throw new BusinessException("You do not have permission to update menu items for this restaurant", HttpStatus.FORBIDDEN);
        }

        MenuItem menuItem = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new MenuItemNotFoundException(menuItemId));

        if (!menuItem.getRestaurant().getId().equals(restaurantId)) {
            throw new BusinessException("Menu item does not belong to this restaurant", HttpStatus.BAD_REQUEST);
        }

        if (request.getName() != null) menuItem.setName(request.getName());
        if (request.getDescription() != null) menuItem.setDescription(request.getDescription());
        if (request.getPriceCents() != null) menuItem.setPriceCents(request.getPriceCents());
        if (request.getAvailable() != null) menuItem.setAvailable(request.getAvailable());

        MenuItem saved = menuItemRepository.save(menuItem);
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItemResponse> listByRestaurant(UUID restaurantId) {
        if (!restaurantRepository.existsById(restaurantId)) {
            throw new RestaurantNotFoundException(restaurantId);
        }

        return menuItemRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MenuItemSummaryResponse> getByIds(List<UUID> ids) {
        return menuItemRepository.findByIdIn(ids)
                .stream()
                .map(this::toSummaryResponse)
                .toList();
    }

    private MenuItemResponse toResponse(MenuItem menuItem) {
        return MenuItemResponse.builder()
                .id(menuItem.getId())
                .restaurantId(menuItem.getRestaurant().getId())
                .name(menuItem.getName())
                .description(menuItem.getDescription())
                .priceCents(menuItem.getPriceCents())
                .available(menuItem.isAvailable())
                .createdAt(menuItem.getCreatedAt())
                .updatedAt(menuItem.getUpdatedAt())
                .build();
    }

    private MenuItemSummaryResponse toSummaryResponse(MenuItem menuItem) {
        return MenuItemSummaryResponse.builder()
                .id(menuItem.getId())
                .restaurantId(menuItem.getRestaurant().getId())
                .name(menuItem.getName())
                .priceCents(menuItem.getPriceCents())
                .available(menuItem.isAvailable())
                .build();
    }
}

