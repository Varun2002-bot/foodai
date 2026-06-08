package com.foodai.order.dto.request;

import com.foodai.order.entity.DeliveryStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateDeliveryStatusRequest {

    @NotNull
    private DeliveryStatus status;
}
