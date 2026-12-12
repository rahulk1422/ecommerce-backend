package com.shopeasy.ecommerce_backend.dto;

import com.shopeasy.ecommerce_backend.entity.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(
        @NotNull(message = "Status is required")
        OrderStatus status
) {
}