package com.foodai.restaurant.controller;

import com.foodai.common.dto.ApiResponse;
import com.foodai.common.utils.ResponseBuilder;
import com.foodai.restaurant.dto.request.CreateMenuItemRequest;
import com.foodai.restaurant.dto.request.UpdateMenuItemRequest;
import com.foodai.restaurant.dto.response.MenuItemResponse;
import com.foodai.restaurant.security.AuthenticatedUser;
import com.foodai.restaurant.service.MenuItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/restaurants/{restaurantId}/menu-items")
@RequiredArgsConstructor
public class MenuItemController {

    private final MenuItemService menuItemService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<MenuItemResponse>>> list(@PathVariable UUID restaurantId) {
        List<MenuItemResponse> menuItems = menuItemService.listByRestaurant(restaurantId);
        return ResponseEntity.ok(ResponseBuilder.success("Menu items fetched successfully", menuItems));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<MenuItemResponse>> create(
            @PathVariable UUID restaurantId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @Valid @RequestBody CreateMenuItemRequest request
    ) {
        MenuItemResponse created = menuItemService.create(
                restaurantId,
                authenticatedUser.id(),
                authenticatedUser.role(),
                request
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ResponseBuilder.success("Menu item created successfully", created));
    }

    @PutMapping("/{menuItemId}")
    public ResponseEntity<ApiResponse<MenuItemResponse>> update(
            @PathVariable UUID restaurantId,
            @PathVariable UUID menuItemId,
            @AuthenticationPrincipal AuthenticatedUser authenticatedUser,
            @Valid @RequestBody UpdateMenuItemRequest request
    ) {
        MenuItemResponse updated = menuItemService.update(
                restaurantId,
                menuItemId,
                authenticatedUser.id(),
                authenticatedUser.role(),
                request
        );
        return ResponseEntity.ok(ResponseBuilder.success("Menu item updated successfully", updated));
    }
}

