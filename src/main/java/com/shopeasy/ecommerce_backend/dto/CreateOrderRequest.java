package com.shopeasy.ecommerce_backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record CreateOrderRequest(
        @NotBlank(message = "Full name is required")
        @Size(min = 3, message = "Name must be at least 3 characters")
        String fullName,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Enter a valid 10-digit phone number")
        String phone,

        @Email(message = "Enter a valid email address")
        String email,

        @NotBlank(message = "Address is required")
        @Size(min = 10, message = "Please enter your full address")
        String address,

        String notes,

        @NotBlank(message = "Payment method is required")
        String paymentMethod,

        @NotEmpty(message = "Order must have at least one item")
        @Valid
        List<OrderItemRequest> items
) {
}