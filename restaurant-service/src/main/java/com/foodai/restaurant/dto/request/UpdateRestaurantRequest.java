package com.foodai.restaurant.dto.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateRestaurantRequest {

    @Size(max = 120)
    private String name;

    @Size(max = 1000)
    private String description;

    @Size(max = 500)
    private String address;

    @Size(max = 40)
    private String phone;

    private Boolean active;
}

