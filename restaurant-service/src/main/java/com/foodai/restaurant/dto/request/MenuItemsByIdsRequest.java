package com.foodai.restaurant.dto.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class MenuItemsByIdsRequest {

    @NotEmpty
    private List<UUID> ids;
}

