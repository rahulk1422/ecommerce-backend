package com.shopeasy.ecommerce_backend.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long productId,
        String name,
        BigDecimal price,
        Integer quantity,
        BigDecimal lineTotal
) {
}