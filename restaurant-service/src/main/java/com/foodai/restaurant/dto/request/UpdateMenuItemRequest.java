package com.foodai.restaurant.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateMenuItemRequest {

    @Size(max = 160)
    private String name;

    @Size(max = 1000)
    private String description;

    @Min(0)
    private Long priceCents;

    private Boolean available;
}

