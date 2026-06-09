package com.foodai.order.client.dto;

import java.util.List;
import java.util.UUID;

public record MenuItemsByIdsRequestDto(List<UUID> ids) {
}

