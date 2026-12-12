package com.shopeasy.ecommerce_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String status,
        LocalDateTime createdAt,
        BigDecimal subtotal,
        BigDecimal shipping,
        BigDecimal total,
        String fullName,
        String phone,
        String email,
        String address,
        String paymentMethod,
        List<OrderItemResponse> items
) {
}