package com.foodai.restaurant.controller;

import com.foodai.common.dto.ApiResponse;
import com.foodai.common.utils.ResponseBuilder;
import com.foodai.restaurant.dto.request.MenuItemsByIdsRequest;
import com.foodai.restaurant.dto.response.MenuItemSummaryResponse;
import com.foodai.restaurant.service.MenuItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/internal/menu-items")
@RequiredArgsConstructor
public class InternalMenuItemController {

    private final MenuItemService menuItemService;

    @PostMapping("/by-ids")
    public ResponseEntity<ApiResponse<List<MenuItemSummaryResponse>>> getByIds(@Valid @RequestBody MenuItemsByIdsRequest request) {
        List<MenuItemSummaryResponse> menuItems = menuItemService.getByIds(request.getIds());
        return ResponseEntity.ok(ResponseBuilder.success("Menu items fetched successfully", menuItems));
    }
}

